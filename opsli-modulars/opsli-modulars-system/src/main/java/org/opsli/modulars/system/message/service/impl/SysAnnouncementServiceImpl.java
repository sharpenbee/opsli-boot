/**
 * Copyright 2020 OPSLI 快速开发平台 https://www.opsli.com
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package org.opsli.modulars.system.message.service.impl;

import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.opsli.api.wrapper.system.message.SysAnnouncementModel;
import org.opsli.api.wrapper.system.user.UserModel;
import org.opsli.common.enums.DictType;
import org.opsli.common.utils.FieldUtil;
import org.opsli.common.utils.WrapperUtil;
import org.opsli.core.base.service.impl.CrudServiceImpl;
import org.opsli.core.utils.UserUtil;
import org.opsli.modulars.system.message.entity.SysAnnouncement;
import org.opsli.modulars.system.message.mapper.SysAnnouncementMapper;
import org.opsli.modulars.system.message.service.ISysAnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统公告 Service Impl
 *
 * @author OPSLI
 * @date 2026-05-02
 */
@Service
public class SysAnnouncementServiceImpl extends CrudServiceImpl<SysAnnouncementMapper, SysAnnouncement, SysAnnouncementModel>
    implements ISysAnnouncementService {

    @Autowired(required = false)
    private SysAnnouncementMapper mapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysAnnouncementModel insert(SysAnnouncementModel model) {
        if(model == null){
            return null;
        }

        UserModel currUser = UserUtil.getUser();
        model.setPublishBy(Convert.toLong(currUser.getId()));
        model.setStatus(DictType.NO_YES_NO.getValue());

        return super.insert(model);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean publish(String id) {
        if(StringUtils.isEmpty(id)){
            return false;
        }

        SysAnnouncementModel model = this.get(id);
        if(model == null){
            return false;
        }

        UserModel currUser = UserUtil.getUser();
        model.setStatus(DictType.NO_YES_YES.getValue());
        model.setPublishBy(Convert.toLong(currUser.getId()));
        model.setPublishTime(new Date());

        this.update(model);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SysAnnouncementModel> getValidAnnouncements() {
        Date now = new Date();
        QueryWrapper<SysAnnouncement> queryWrapper = new QueryWrapper<>();

        queryWrapper.eq("status", DictType.NO_YES_YES.getValue())
                .eq(FieldUtil.humpToUnderline("deleted"), DictType.NO_YES_NO.getValue())
                .and(wrapper -> wrapper.isNull("expire_time").or().gt("expire_time", now))
                .orderByDesc("publish_time");

        List<SysAnnouncement> list = super.findList(queryWrapper);
        return list.stream()
                .map(entity -> WrapperUtil.transformInstance(entity, SysAnnouncementModel.class))
                .collect(Collectors.toList());
    }

}
