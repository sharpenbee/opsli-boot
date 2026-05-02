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
package org.opsli.modulars.system.message.web;

import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.opsli.api.base.result.ResultWrapper;
import org.opsli.api.web.system.message.SysMessageApi;
import org.opsli.api.wrapper.system.message.SysMessageModel;
import org.opsli.api.wrapper.system.user.UserModel;
import org.opsli.common.annotation.ApiRestController;
import org.opsli.core.base.controller.BaseRestController;
import org.opsli.core.log.annotation.OperateLogger;
import org.opsli.core.log.enums.ModuleEnum;
import org.opsli.core.log.enums.OperationTypeEnum;
import org.opsli.core.persistence.Page;
import org.opsli.core.persistence.querybuilder.QueryBuilder;
import org.opsli.core.persistence.querybuilder.WebQueryBuilder;
import org.opsli.core.utils.UserUtil;
import org.opsli.modulars.system.message.entity.SysMessage;
import org.opsli.modulars.system.message.service.ISysMessageService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.List;
import java.util.Optional;

/**
 * 个人消息 Controller
 *
 * @author OPSLI
 * @date 2026-05-02
 */
@Tag(name = SysMessageApi.TITLE)
@Slf4j
@ApiRestController("/{ver}/system/message")
public class SysMessageRestController extends BaseRestController<SysMessage, SysMessageModel, ISysMessageService>
        implements SysMessageApi {

    /**
     * 消息 查一条
     * @param model 模型
     * @return ResultWrapper
     */
    @Operation(summary = "获得单条消息 - ID")
    @Override
    public ResultWrapper<SysMessageModel> get(SysMessageModel model) {
        model = IService.get(model);
        return ResultWrapper.getSuccessResultWrapper(model);
    }

    /**
     * 消息 查询分页
     * @param pageNo 当前页
     * @param pageSize 每页条数
     * @param request request
     * @return ResultWrapper
     */
    @Operation(summary = "获得分页数据 - 查询构造器")
    @PreAuthorize("hasAuthority('system_message_select')")
    @Override
    public ResultWrapper<?> findPage(Integer pageNo, Integer pageSize, HttpServletRequest request) {

        QueryBuilder<SysMessage> queryBuilder = new WebQueryBuilder<>(IService.getEntityClass(), request.getParameterMap());
        QueryWrapper<SysMessage> wrapper = queryBuilder.build();

        Page<SysMessage, SysMessageModel> page = new Page<>(pageNo, pageSize);
        page.setQueryWrapper(wrapper);
        page = IService.findPage(page);

        return ResultWrapper.getSuccessResultWrapper(page.getPageData());
    }

    /**
     * 消息 新增
     * @param model 模型
     * @return ResultWrapper
     */
    @Operation(summary = "新增消息")
    @PreAuthorize("hasAuthority('system_message_insert')")
    @OperateLogger(description = "新增消息",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.INSERT, db = true)
    @Override
    public ResultWrapper<?> insert(SysMessageModel model) {
        IService.insert(model);
        return ResultWrapper.getSuccessResultWrapperByMsg("新增消息成功");
    }

    /**
     * 消息 修改
     * @param model 模型
     * @return ResultWrapper
     */
    @Operation(summary = "修改消息")
    @PreAuthorize("hasAuthority('system_message_update')")
    @OperateLogger(description = "修改消息",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.UPDATE, db = true)
    @Override
    public ResultWrapper<?> update(SysMessageModel model) {
        super.demoError();
        IService.update(model);
        return ResultWrapper.getSuccessResultWrapperByMsg("修改消息成功");
    }

    /**
     * 消息 删除
     * @param id ID
     * @return ResultWrapper
     */
    @Operation(summary = "删除消息数据")
    @PreAuthorize("hasAuthority('system_message_delete')")
    @OperateLogger(description = "删除消息数据",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.DELETE, db = true)
    @Override
    public ResultWrapper<?> del(String id){
        super.demoError();
        IService.delete(id);
        return ResultWrapper.getSuccessResultWrapperByMsg("删除消息成功");
    }

    /**
     * 消息 批量删除
     * @param ids ID 数组
     * @return ResultWrapper
     */
    @Operation(summary = "批量删除消息数据")
    @PreAuthorize("hasAuthority('system_message_delete')")
    @OperateLogger(description = "批量删除消息数据",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.DELETE, db = true)
    @Override
    public ResultWrapper<?> delAll(String ids){
        super.demoError();
        String[] idArray = Convert.toStrArray(ids);
        IService.deleteAll(idArray);
        return ResultWrapper.getSuccessResultWrapperByMsg("批量删除消息成功");
    }

    /**
     * 标记消息为已读
     * @param id 消息ID
     * @return ResultWrapper
     */
    @Operation(summary = "标记消息为已读")
    @Override
    public ResultWrapper<?> markAsRead(String id) {
        UserModel currUser = UserUtil.getUser();
        boolean success = IService.markAsRead(id, Convert.toLong(currUser.getId()));
        if(success){
            return ResultWrapper.getSuccessResultWrapperByMsg("标记已读成功");
        }
        return ResultWrapper.getErrorResultWrapper("标记已读失败");
    }

    /**
     * 获取当前用户未读消息数量
     * @return ResultWrapper
     */
    @Operation(summary = "获取当前用户未读消息数量")
    @Override
    public ResultWrapper<Integer> countUnread() {
        UserModel currUser = UserUtil.getUser();
        int count = IService.countUnread(Convert.toLong(currUser.getId()));
        return ResultWrapper.getSuccessResultWrapper(count);
    }

    /**
     * 获取当前用户消息列表
     * @param isRead 是否已读（null表示查询全部）
     * @return ResultWrapper
     */
    @Operation(summary = "获取当前用户消息列表")
    @Override
    public ResultWrapper<List<SysMessageModel>> getMyMessages(String isRead) {
        UserModel currUser = UserUtil.getUser();
        List<SysMessageModel> list = IService.getMessagesByUser(Convert.toLong(currUser.getId()), isRead);
        return ResultWrapper.getSuccessResultWrapper(list);
    }

    /**
     * 消息 Excel 导出认证
     *
     * @param type 类型
     * @param request request
     */
    @Operation(summary = "Excel 导出认证")
    @PreAuthorize("hasAnyAuthority('system_message_export', 'system_message_import')")
    @Override
    public ResultWrapper<String> exportExcelAuth(String type, HttpServletRequest request) {
        Optional<String> certificateOptional =
                super.excelExportAuth(type, SysMessageApi.SUB_TITLE, request);
        if(certificateOptional.isEmpty()){
            return ResultWrapper.getErrorResultWrapper();
        }
        return ResultWrapper.getSuccessResultWrapper(certificateOptional.get());
    }

    /**
     * 消息 Excel 导出
     * @param response response
     */
    @Operation(summary = "导出Excel")
    @PreAuthorize("hasAuthority('system_message_export')")
    @OperateLogger(description = "导出Excel",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.SELECT, db = true)
    @Override
    public void exportExcel(String certificate, HttpServletResponse response) {
        super.excelExport(certificate, response);
    }

    /**
     * 消息 Excel 导入
     * @param request 文件流 request
     * @return ResultWrapper
     */
    @Operation(summary = "导入Excel")
    @PreAuthorize("hasAuthority('system_message_import')")
    @OperateLogger(description = "消息 Excel 导入",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.INSERT, db = true)
    @Override
    public ResultWrapper<?> importExcel(MultipartHttpServletRequest request) {
        return super.importExcel(request);
    }

}
