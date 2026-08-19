package com.ecommerce_be.service.minio;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MinioService {
    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.public-url}")
    private String minioPublicUrl;

    public String uploadFile(MultipartFile file){
        try{
            // Tạo bucket nếu chưa có
            boolean found = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
            );  

            if(!found){
                minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(bucketName).build()
                );
            }
            
            String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();

            minioClient.putObject(
                PutObjectArgs.builder()
                .bucket(bucketName)
                .object(fileName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build()
            );

            return fileName;
        } catch (Exception e) {
            throw new RuntimeException("Error uploading file to MinIO: " + e.getMessage());
        }
    }

    public InputStream downloadFile(String fileName){
        try{
            return minioClient.getObject(
                GetObjectArgs.builder()
                .bucket(bucketName)
                .object(fileName)
                .build()
            );
        } catch(Exception e){
            throw new RuntimeException("Error downloading file from MinIO: " + e.getMessage());
        }
    }

    public void deleteFile(String fileName){
        try{
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                .bucket(bucketName)
                .object(fileName)
                .build()
            );
        } catch(Exception e) {
            throw new RuntimeException("Error deleting file from MinIO: " + e.getMessage());
        }
    }

    public String getPublicUrl(String storedFileName){
        return minioPublicUrl + "/" + bucketName + "/" + storedFileName;
    }
}
