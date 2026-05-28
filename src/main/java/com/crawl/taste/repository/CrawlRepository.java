package com.crawl.taste.repository;

import com.crawl.taste.entity.CrawledData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrawlRepository extends JpaRepository<CrawledData,String > {


}
