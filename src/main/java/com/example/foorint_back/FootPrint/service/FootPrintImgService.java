package com.example.foorint_back.FootPrint.service;

import com.example.foorint_back.Common.response.CommonImgResponse;
import com.example.foorint_back.FootPrint.entity.FootPrintImg;
import com.example.foorint_back.FootPrint.repository.FootPrintImgRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FootPrintImgService {
    private final FootPrintImgRepository footPrintImgRepository;
    private final String UPLOAD_DIR = "D:\\Y2026\\Projects\\foorint_back\\uploads";


    @Transactional // 이미지 저장 Service
    public List<String> savedFoorintImg(List<MultipartFile> fileList) {
        if (fileList == null || fileList.isEmpty()) {
            throw new IllegalArgumentException("이미지를 업로드해주세요.");
        }

        if (fileList.size() > 5) {
            throw new IllegalArgumentException("이미지는 최대 5개까지 업로드 가능합니다.");
        }

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            List<String> imgUrls = new ArrayList<>();

            for (MultipartFile file : fileList) {
                if (file == null || file.isEmpty()) {
                    continue;
                }

                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String fileName = UUID.randomUUID() + extension;

                Path filePath = uploadPath.resolve(fileName);

                file.transferTo(filePath.toFile());

                imgUrls.add(fileName);
            }

            return imgUrls;
        } catch (IOException e) {
            throw new RuntimeException("이미지 저장 실패", e);
        }
    }

    @Transactional // 발자국 code에 맞는 이미지 조회 Service
    public List<CommonImgResponse> findByFootPrintCode(Long footPrintCode) {
        List<FootPrintImg> imgList = footPrintImgRepository.findByFootPrint_Code(footPrintCode);

        if (imgList.isEmpty()) {
            return Collections.emptyList();
        }

        return imgList.stream()
                .map(item -> CommonImgResponse.builder()
                    .code(item.getCode())
                    .folderName(item.getFolderName())
                    .imgUrl(item.getImgUrl())
                    .build())
                .toList();
    }

    @Transactional // 발자국 code에 맞는 첫번째 이미지 조회 Service
    public CommonImgResponse firstImgFindByFootPrintCode(Long footPrintCode) {
        List<FootPrintImg> imgList = footPrintImgRepository.findByFootPrint_Code(footPrintCode);

        if (imgList.isEmpty()) {
            return null;
        }

        FootPrintImg firstImg = imgList.get(0);

        return CommonImgResponse.builder()
                .code(firstImg.getCode())
                .folderName(firstImg.getFolderName())
                .imgUrl(firstImg.getImgUrl())
                .build();
    }
}
