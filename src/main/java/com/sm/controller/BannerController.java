package com.sm.controller;


import com.sm.domain.po.Img;
import com.sm.domain.query.BannerPageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/banners")
@RequiredArgsConstructor
public class BannerController {
    @GetMapping
    public List<String> getBanners() throws IOException {
        String dirPath = "D:\\spring+Vue\\spring cloud\\hmall-nginx\\html\\hmall-portal\\img\\banner";
        // 使用Paths获取目录路径
        Path dir = Paths.get(dirPath);

        // 校验路径合法性（防止目录遍历攻击）
        if (!Files.isDirectory(dir)) {
            throw new IllegalArgumentException("无效的目录路径: " + dirPath);
        }

        // 使用Files.list获取目录下所有条目
        try (Stream<Path> stream = Files.list(dir)) {
            return stream
                    .filter(path -> !Files.isDirectory(path)) // 可选：过滤掉子目录
                    .map(Path::getFileName)   // 提取文件名
                    .map(Path::toString)      // 转为字符串
                    .collect(Collectors.toList());
        }
    }
    @GetMapping("/page")
    public BannerPageQuery getBannerByPage(@RequestParam("pageNo") Long pageNo, @RequestParam("pageSize")Long pageSize) throws IOException {
        String dirPath = "D:\\spring+Vue\\spring cloud\\hmall-nginx\\html\\hmall-portal\\img\\banner";
        // 使用Paths获取目录路径
        Path dir = Paths.get(dirPath);

        // 校验路径合法性（防止目录遍历攻击）
        if (!Files.isDirectory(dir)) {
            throw new IllegalArgumentException("无效的目录路径: " + dirPath);
        }
        List<String> list;
        // 使用Files.list获取目录下所有条目
        try (Stream<Path> stream = Files.list(dir)) {
             list = stream
                    .filter(path -> !Files.isDirectory(path)) // 可选：过滤掉子目录
                    .map(Path::getFileName)   // 提取文件名
                    .map(Path::toString)      // 转为字符串
                    .collect(Collectors.toList());
        }
        BannerPageQuery query = new BannerPageQuery();
        int size = list.size();
        query.setTotal((long) size);
        List<String> subList = list.subList((int) ((pageNo - 1) * pageSize), Math.min((int) (pageNo * pageSize), size));
        ArrayList<Img> imgs = new ArrayList<>();
        for (String s:subList){
            imgs.add(new Img(s));
        }
        query.setList(imgs);
        return query;
    }

    @PostMapping
    public String addBanner(@RequestParam("file") MultipartFile marketFile) throws IOException {
        String dirPath = "D:\\spring+Vue\\spring cloud\\hmall-nginx\\html\\hmall-portal\\img\\banner\\";
        Path dir = Paths.get(dirPath);
        String name = marketFile.getOriginalFilename();
        List<String> list;
        // 使用Files.list获取目录下所有条目
        try (Stream<Path> stream = Files.list(dir)) {
            list = stream
                    .filter(path -> !Files.isDirectory(path)) // 可选：过滤掉子目录
                    .map(Path::getFileName)   // 提取文件名
                    .map(Path::toString)      // 转为字符串
                    .collect(Collectors.toList());
        }
        if (list.contains(name)) {
            throw new RuntimeException("名字重复");
        }
        BufferedInputStream inputStream = new BufferedInputStream(marketFile.getInputStream());
        BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(dirPath+name));
        byte[] byf = new byte[1024];
        int len = 0;
        while ((len=inputStream.read(byf))!=-1){
            outputStream.write(byf,0,len);
            outputStream.flush();
        }
        inputStream.close();
        outputStream.close();
        return name;
    }

    @DeleteMapping
    public boolean deleteBanner(@RequestParam("name") String name) throws IOException {
        System.out.println(name);
        String dirPath = "D:\\spring+Vue\\spring cloud\\hmall-nginx\\html\\hmall-portal\\img\\banner\\";
        String decode = URLDecoder.decode(name, StandardCharsets.UTF_8);
        dirPath+=decode;
        System.out.println(dirPath);
        Path dir = Paths.get(dirPath);
        if (Files.exists(dir)){
            Files.delete(dir);
            return true;
        }
        return false;
    }

}
