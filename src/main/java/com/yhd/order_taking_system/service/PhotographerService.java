package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.entity.Photographer;

import java.util.List;
import java.util.Optional;

public interface PhotographerService {
    Result addPhotographer(Photographer photographer);
    void updatePhotographer(Photographer photographer);
    void deletePhotographer(Long id);
    Optional<List<Photographer>> getPhotographerById(String name,String phone,Integer certificationStatus);
    PageResult<Photographer> getPhotographersByPage(int pageNum, int pageSize);
}