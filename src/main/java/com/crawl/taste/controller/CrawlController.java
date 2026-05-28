package com.crawl.taste.controller;

import com.crawl.taste.service.CrawlService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashSet;

@Controller
@AllArgsConstructor
public class CrawlController {

    CrawlService crawlService ;

    @PostMapping("/crawl")
    public String startCrawl(@RequestParam String url){
//        System.out.println(url);
//        StringBuilder dataNuckget= new StringBuilder();
        HashSet hs = new HashSet();
        crawlService.crawl(url,2,hs);
        return  "crawled";
    }



    @GetMapping("/")
    public String home(){
        return "home";
    }


}
