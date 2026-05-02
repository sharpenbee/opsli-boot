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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.opsli.api.wrapper.system.message.SysMessageModel;
import org.opsli.common.enums.DictType;
import org.opsli.common.utils.FieldUtil;
import org.opsli.common.utils.WrapperUtil;
import org.opsli.core.base.service.impl.CrudServiceImpl;
import org.opsli.modulars.system.message.entity.SysMessage;
import org.opsli.modulars.system.message.mapper.SysMessageMapper;
import org.opsli.modulars.system.message.service.ISysMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 个人消息 Service Impl
 *
 * @author OPSLI
 * @date 2026-05-02
 */
@Service
public class SysMessageServiceImpl extends CrudServiceImpl<SysMessageMapper, SysMessage, SysMessageModel>
    implements ISysMessageService {

    @Autowired(required = false)
    private SysMessageMapper mapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysMessageModel insert(SysMessageModel model) {
        if(model == null){
            return null;
        }

        model.setIsRead(DictType.NO_YES_NO.getValue());
        if(model.getSendTime() == null){
            model.setSendTime(new Date());
        }

        return super.insert(model);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(String id, Long userId) {
        if(StringUtils.isEmpty(id) || userId == null){
            return false;
        }

        SysMessageModel model = this.get(id);
        if(model == null || !userId.equals(model.getUserId())){
            return false;
        }

        if(DictType.NO_YES_YES.getValue().equals(model.getIsRead())){
            return true;
        }

        model.setIsRead(DictType.NO_YES_YES.getValue());
        model.setReadTime(new Date());
        this.update(model);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public int countUnread(Long userId) {
        if(userId == null){
            return 0;
        }
        return mapper.countUnreadByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SysMessageModel> getMessagesByUser(Long userId, String isRead) {
        if(userId == null){
            return null;
        }

        QueryWrapper<SysMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq(FieldUtil.humpToUnderline("deleted"), DictType.NO_YES_NO.getValue());

        if(StringUtils.isNotEmpty(isRead)){
            queryWrapper.eq("is_read", isRead);
        }

        queryWrapper.orderByDesc("send_time");

        List<SysMessage> list = super.findList(queryWrapper);
        return list.stream()
                .map(entity -> WrapperUtil.transformInstance(entity, SysMessageModel.class))
                .collect(Collectors.toList());
    }

}
