package org.daeng2go.daeng2go_server.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.session.ClientSession;
import org.apache.sshd.common.config.keys.FilePasswordProvider;
import org.apache.sshd.common.config.keys.loader.KeyPairResourceLoader;
import org.apache.sshd.common.util.net.SshdSocketAddress;
import org.apache.sshd.common.util.security.SecurityUtils;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.util.Collection;
import java.util.concurrent.TimeUnit;


/**
 * 업 무 : MyBatisConfig 클래스
 * 설 명 : 로컬 DB, 개발 DB 연결 관련 설정 / local, dev 속성에 따라 자동으로 변경
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-03   		최초작성
 */
@Configuration
@Slf4j
@EnableTransactionManagement
@RequiredArgsConstructor
@MapperScan(basePackages="org.daeng2go.daeng2go_server.**.mapper")
public class MybatisConfig {

    @Value(value = "${spring.datasource.driver-class-name}")
    String driverClassName;

    @Value(value = "${spring.datasource.url}")
    String jdbcUrl;

    @Value(value = "${spring.datasource.username}")
    String dbUserName;

    @Value(value = "${spring.datasource.password}")
    String dbUserPw;

    @Value(value = "${mybatis.mapper-locations}")
    String mapperPath;

    @Value(value = "${mybatis.config-location}")
    String configPath;

    @Profile("local")
    @Bean
    public DataSource dataSourceWithSsh(
            @Value(value = "${ssh.host}") String sshHost,
            @Value(value = "${ssh.user}") String sshUsername,
            @Value(value = "${ssh.ssh_port}") int sshPort,
            @Value(value = "${ssh.private_key}") String sshPrivateKey,
            @Value(value = "${ssh.passphrase}") String sshPassphrase,
            @Value(value = "${ssh.local_port}") int sshLocalPort,
            @Value(value = "${ssh.remote_host}") String sshRemoteHost,
            @Value(value = "${ssh.remote_port}") int sshRemotePort) throws Exception {

        // SSH 연결설정
        SshClient client = SshClient.setUpDefaultClient();
        client.start();

        // 암호키 경로와 암호키에 설정된 패스워드 부분 설정
        KeyPairResourceLoader loader = SecurityUtils.getKeyPairResourceParser();
        Path path = Paths.get(sshPrivateKey);
        Collection<KeyPair> keys = loader.loadKeyPairs(null, path, FilePasswordProvider.of(sshPassphrase));

        // 세션생성 (SSH 계정, SSH 호스트 주소, SSH 포트)
        ClientSession session = client.connect(sshUsername, sshHost, sshPort).verify(10, TimeUnit.SECONDS).getSession();

        // 세션에 접속하기 위한 인증
        session.addPublicKeyIdentity(keys.iterator().next());
        session.auth().verify(10, TimeUnit.SECONDS);

        // 포트 포워딩 설정
        SshdSocketAddress localAddress = new SshdSocketAddress("localhost", sshLocalPort);
        SshdSocketAddress remoteAddress = new SshdSocketAddress(sshRemoteHost, sshRemotePort);

        // SSH 접속 시작
        session.startLocalPortForwarding(localAddress, remoteAddress);

        // SSH 접속 후 DB 접속
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(driverClassName);
        dataSource.setUrl(jdbcUrl);
        dataSource.setUsername(dbUserName);
        dataSource.setPassword(dbUserPw);

        return dataSource;
    }

    @Profile({"dev", "prod"})
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(driverClassName);
        dataSource.setUrl(jdbcUrl);
        dataSource.setUsername(dbUserName);
        dataSource.setPassword(dbUserPw);
        return dataSource;
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);

        // mybatis-config.xml 설정
        Resource mybatisConfig = new ClassPathResource(configPath);
        sessionFactory.setConfigLocation(mybatisConfig);

        // mapper.xml 위치 설정
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] mapperLocations = resolver.getResources(mapperPath);
        sessionFactory.setMapperLocations(mapperLocations);

        return sessionFactory.getObject();
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
