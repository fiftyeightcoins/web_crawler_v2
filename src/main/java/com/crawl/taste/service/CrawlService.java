package com.crawl.taste.service;

import com.crawl.taste.entity.CrawledData;
import com.crawl.taste.repository.CrawlRepository;
import lombok.AllArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
@Service
@AllArgsConstructor
public class CrawlService {


    CrawlRepository crawlRepository;

    public void crawl(String url,  int depth, Set<String> visited) {
        if(depth<=0) return ;
        String cleanUrl = url.contains("#") ? url.substring(0, url.indexOf("#")) : url;

        if (visited.contains(cleanUrl)) return;  // cleanUrl
        visited.add(cleanUrl);  // cleanUrl
        //bhai ek se lele phle
        try {
            System.out.println("depth is  " + depth + "  " + cleanUrl);


            StringBuilder dataBucket= new StringBuilder();

            Document doc = Jsoup.connect(cleanUrl)  // cleanUrl
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();



            Elements paras = doc.getElementsByTag("p");
            for (Element para : paras) {
                dataBucket.append(para.text() + " ");
            }


            CrawledData cd= new CrawledData();

            cd.setUrl(url);
            cd.setData(dataBucket);

//            crawlRepository.save(cd);

            String entry = String.format(
                    "URL: %s%nTimestamp: %s%nData:%n%s%n%s%n",
                    url,
                    LocalDateTime.now(),
                    dataBucket,
                    "-".repeat(80)   // separator between entries
            );
            System.out.println("like le bhai file me kisi");
            Path filePath = Paths.get(System.getProperty("user.dir"), "crawled_data.txt");
            try {
                Files.write(
                        Paths.get("crawled_data.txt"),
                        entry.getBytes(),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
                System.out.println("Written to: " + filePath.toAbsolutePath());
            } catch (IOException e) {
                System.err.println("Failed to write file: " + e.getMessage());
            }

            if(depth==1) return;
            //leliya bhai
            // baki links se bhi le
            //kaise?
            //links collect kr phle
            Elements allLinksInPage = doc.select("div#mw-content-text a[href]");

            // yahi fix hai            //aage?
            //recuusion bhai recccc
            for (Element el : allLinksInPage) {
                String nextUrl = el.attr("abs:href");
                if (!nextUrl.startsWith("http")) continue;


                try {
                    String baseDomain = new java.net.URL(cleanUrl).getHost();
                    String nextDomain = new java.net.URL(nextUrl).getHost();
                    if (!nextDomain.equals(baseDomain)) continue;
                } catch (java.net.MalformedURLException e) {
                    continue;
                }

                String path = nextUrl.split("\\?")[0];
                if (!path.contains("/wiki/")) continue;
                if (path.contains("Special:")) continue;
                if (path.contains("Wikipedia:")) continue;
                if (path.contains("Help:")) continue;
                if (path.contains("Portal:")) continue;
                if (path.contains("Talk:")) continue;
                if (path.contains("User:")) continue;
                if (path.contains("File:")) continue;

                crawl(nextUrl,  depth-- , visited);
            }





        } catch (IllegalArgumentException e) {
        } catch (org.jsoup.HttpStatusException e) {
        } catch (IOException e) {
            throw new RuntimeException("the fetching data from a link failed " + e);
        }
    }
}