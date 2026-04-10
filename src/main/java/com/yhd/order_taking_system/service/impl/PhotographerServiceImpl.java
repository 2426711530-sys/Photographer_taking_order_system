package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.entity.Photographer;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.service.PhotographerService;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.utils.DesensitizationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PhotographerServiceImpl implements PhotographerService {

    @Autowired
    private PhotographerMapper photographerMapper;
    @Override
    public Result addPhotographer(Photographer photographer) {
        //通过电话号码进行绑定 当用户小程序注册时选择时默认选择角色为0，客户，
        //当用户选择注册摄影师时，填写相关信息身份证号，填写手机号码等等，点击确定注册时
        //select id from photographer where card_id = #{cardId}
        //id!=null
        //判断该身份证是否有记录 if 有记录判断摄影师账号是否绑定user_id
        //select user_id from photographer where id = #{id} if id==null
        //没有记录 更新user_id根据card_id更新
        //update photographer set user_id = #{userId} where id = #{id}
        //直接显示已有账户可以直接绑定。
        //如果仅仅后台进行数据的修改那就不进行对于角色数据库的绑定，当用户进行主动注册才添加角色的绑定
        photographerMapper.insert(photographer);
        return Result.success("添加成功");
    }

    @Override
    public void updatePhotographer(Photographer photographer) {
        photographerMapper.updateById(photographer);
    }

    @Override
    public void deletePhotographer(Long id) {
        photographerMapper.deleteById(id);
    }

@Override
public Optional<List<Photographer>> getPhotographerById(String name, String phone, Integer certificationStatus) {
    List<Photographer> list = photographerMapper.findByConditions(name, phone, certificationStatus);
    if (!list.isEmpty()){
        list.forEach(photographer -> {
            photographer.setIdCard(DesensitizationUtil.maskIdCard(photographer.getIdCard()));
        });
        return Optional.of(list);
    }
    return Optional.empty();
}



    @Override
    public PageResult<Photographer> getPhotographersByPage(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Photographer> list = photographerMapper.findAll();
        list.forEach(photographer -> {
            photographer.setPhone(DesensitizationUtil.maskPhone(photographer.getPhone()));
            photographer.setIdCard(DesensitizationUtil.maskIdCard(photographer.getIdCard()));
        });
        return PageResult.build(pageNum, pageSize, list.size(), list);
    }
}
