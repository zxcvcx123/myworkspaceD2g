package org.daeng2go.daeng2go_server.common.util.imageresize;

import com.amazonaws.util.IOUtils;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.*;

/**
 * 업 무 : ImageResizerUtil 클래스
 * 설 명 : ImageResizing 설정 및 생성
 * <p>
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 이희수     			2024-07-16   		최초작성
 */
@Slf4j
@Component
public class ImageResizerUtil {


    @Value("${s3.upload.file.size}")
    private String UPLOADSIZE;

    /**
     * @param bufferedImage 이미지
     * @throws IOException
     * @Method - imageSizeCheckAndReSize1
     * @Date - 24.08.20
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 이미지 리사이징 진행
     * @Return - BufferedImage
     */
    public BufferedImage imageSizeCheckAndReSize(BufferedImage bufferedImage) throws Exception {

        log.info(" ========== !!!! 이미지 리사이징 시작 !!!! ========== ");

        double resizeScale =  Math.round((1080.0/bufferedImage.getWidth()) * 1000) / 1000.0;

        BufferedImage resizedImage = Thumbnails.of(bufferedImage)
                .scale(resizeScale)
                .asBufferedImage();

        return resizedImage;
    }


    public int getImageOrientation(MultipartFile multipartFile) throws Exception {
        try (InputStream inputStream = multipartFile.getInputStream()) {
            Metadata metadata = ImageMetadataReader.readMetadata(inputStream);
            ExifIFD0Directory directory = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);

            if (directory != null && directory.containsTag(ExifIFD0Directory.TAG_ORIENTATION)) {
                return directory.getInt(ExifIFD0Directory.TAG_ORIENTATION);
            }
        }
        return 1; // 기본 방향(회전 없음)
    }


    /**
     * @param bufferedImage 이미지
     * @param orientation   회전 상태 / 1: 정상
     * @throws IOException
     * @Method - changImgOrientation
     * @Date - 24.08.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - (24.08.19 안드로이드 이슈: 이미지가 회전되서 업로드 되서 원본 이미지 값에 따라 회전) / 1로 넘어오는거면 정상
     * @Return - BufferedImage
     */
    public BufferedImage changImgOrientation(BufferedImage bufferedImage, int orientation) {


        /*
            1: 기본 방향 (회전 없음)
            2: 수평 뒤집기 (왼쪽-오른쪽 반전)
            3: 180도 회전
            4: 수직 뒤집기 (위-아래 반전)
            5: 90도 시계 방향 회전 후 수직 뒤집기
            6: 90도 시계 방향 회전
            7: 90도 반시계 방향 회전 후 수평 뒤집기
            8: 90도 반시계 방향 회전
         */

        log.info(" ========== 이미지 회전방향: " + orientation + " ========== ");
        
        switch (orientation) {
            case 3:
                log.info(" ========== 이미지 180도 회전 ========== ");
                return rotateImage(bufferedImage, 180); // 180도 회전
            case 4:
                log.info(" ========== 이미지 상하 반전 ========== ");
                return flipImageVertically(bufferedImage); // 상하 반전
            case 6:
                log.info(" ========== 이미지 90도 시계 방향 회전 ========== ");
                return rotateImage(bufferedImage, 90); // 90도 시계 방향 회전
            case 8:
                log.info(" ========== 이미지 90도 반시계 방향 회전 ========== ");
                return rotateImage(bufferedImage, -90); // 90도 반시계 방향 회전
            default:
                log.info(" ========== 이미지 회전 필요 없음 ========== ");
                return bufferedImage; // 회전 필요 없음
        }
    }

    /**
     * @param image 이미지
     * @param angle 회전 수
     * @throws IOException
     * @Method - rotateImage
     * @Date - 24.08.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 이미지 회전 시키기
     * @Return - BufferedImage
     */
    public BufferedImage rotateImage(BufferedImage image, double angle) {

        // 원본 이미지 크기 확인
        int width = image.getWidth();
        int height = image.getHeight();

        // 새로운 이미지 크기를 계산
        int newWidth = (int) Math.abs(width * Math.cos(Math.toRadians(angle))) + (int) Math.abs(height * Math.sin(Math.toRadians(angle)));
        int newHeight = (int) Math.abs(height * Math.cos(Math.toRadians(angle))) + (int) Math.abs(width * Math.sin(Math.toRadians(angle)));

        // 회전된 이미지를 담을 BufferedImage 생성
        BufferedImage rotatedImage = new BufferedImage(newWidth, newHeight, image.getType());

        // Graphics2D 객체 생성
        Graphics2D g2d = rotatedImage.createGraphics();

        // 회전 변환 설정
        AffineTransform transform = new AffineTransform();
        transform.translate((newWidth - width) / 2, (newHeight - height) / 2);
        transform.rotate(Math.toRadians(angle), width / 2, height / 2);

        // 원본 이미지를 회전하여 그리기
        g2d.setTransform(transform);
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();

        return rotatedImage;
    }


    /**
     * @param image 이미지
     * @throws IOException
     * @Method - rotateImage
     * @Date - 24.08.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 이미지 좌우반전
     * @Return - BufferedImage
     */
    public BufferedImage flipImageHorizontally(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage flippedImage = new BufferedImage(width, height, image.getType());

        Graphics2D g2d = flippedImage.createGraphics();
        g2d.drawImage(image, 0, 0, width, height, width, 0, 0, height, null);
        g2d.dispose();


        return flippedImage;
    }

    /**
     * @param image 이미지
     * @throws IOException
     * @Method - rotateImage
     * @Date - 24.08.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 이미지 상하반전
     * @Return - BufferedImage
     */
    public BufferedImage flipImageVertically(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage flippedImage = new BufferedImage(width, height, image.getType());

        Graphics2D g2d = flippedImage.createGraphics();
        g2d.drawImage(image, 0, 0, width, height, 0, height, width, 0, null);
        g2d.dispose();

        return flippedImage;
    }

    /**
     * @param filename String
     * @Method - getFileExtension
     * @Date - 24.07.16
     * @Writter - 이희수
     * @EditHistory -
     * @Discript - 이미지 확장자 반환
     * @Return - String
     */
    public String getFileExtension(String filename) {
        if (filename == null) {
            return null;
        }
        String[] parts = filename.split("\\.");
        return parts.length > 1 ? parts[parts.length - 1] : "";
    }

}
