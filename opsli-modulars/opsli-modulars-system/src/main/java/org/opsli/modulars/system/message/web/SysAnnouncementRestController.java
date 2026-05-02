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
import org.opsli.api.web.system.message.SysAnnouncementApi;
import org.opsli.api.wrapper.system.message.SysAnnouncementModel;
import org.opsli.common.annotation.ApiRestController;
import org.opsli.core.base.controller.BaseRestController;
import org.opsli.core.log.annotation.OperateLogger;
import org.opsli.core.log.enums.ModuleEnum;
import org.opsli.core.log.enums.OperationTypeEnum;
import org.opsli.core.persistence.Page;
import org.opsli.core.persistence.querybuilder.QueryBuilder;
import org.opsli.core.persistence.querybuilder.WebQueryBuilder;
import org.opsli.modulars.system.message.entity.SysAnnouncement;
import org.opsli.modulars.system.message.service.ISysAnnouncementService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.List;
import java.util.Optional;

/**
 * 系统公告 Controller
 *
 * @author OPSLI
 * @date 2026-05-02
 */
@Tag(name = SysAnnouncementApi.TITLE)
@Slf4j
@ApiRestController("/{ver}/system/announcement")
public class SysAnnouncementRestController extends BaseRestController<SysAnnouncement, SysAnnouncementModel, ISysAnnouncementService>
        implements SysAnnouncementApi {

    /**
     * 公告 查一条
     * @param model 模型
     * @return ResultWrapper
     */
    @Operation(summary = "获得单条公告 - ID")
    @Override
    public ResultWrapper<SysAnnouncementModel> get(SysAnnouncementModel model) {
        model = IService.get(model);
        return ResultWrapper.getSuccessResultWrapper(model);
    }

    /**
     * 公告 查询分页
     * @param pageNo 当前页
     * @param pageSize 每页条数
     * @param request request
     * @return ResultWrapper
     */
    @Operation(summary = "获得分页数据 - 查询构造器")
    @PreAuthorize("hasAuthority('system_announcement_select')")
    @Override
    public ResultWrapper<?> findPage(Integer pageNo, Integer pageSize, HttpServletRequest request) {

        QueryBuilder<SysAnnouncement> queryBuilder = new WebQueryBuilder<>(IService.getEntityClass(), request.getParameterMap());
        QueryWrapper<SysAnnouncement> wrapper = queryBuilder.build();

        Page<SysAnnouncement, SysAnnouncementModel> page = new Page<>(pageNo, pageSize);
        page.setQueryWrapper(wrapper);
        page = IService.findPage(page);

        return ResultWrapper.getSuccessResultWrapper(page.getPageData());
    }

    /**
     * 公告 新增
     * @param model 模型
     * @return ResultWrapper
     */
    @Operation(summary = "新增公告")
    @PreAuthorize("hasAuthority('system_announcement_insert')")
    @OperateLogger(description = "新增公告",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.INSERT, db = true)
    @Override
    public ResultWrapper<?> insert(SysAnnouncementModel model) {
        IService.insert(model);
        return ResultWrapper.getSuccessResultWrapperByMsg("新增公告成功");
    }

    /**
     * 公告 修改
     * @param model 模型
     * @return ResultWrapper
     */
    @Operation(summary = "修改公告")
    @PreAuthorize("hasAuthority('system_announcement_update')")
    @OperateLogger(description = "修改公告",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.UPDATE, db = true)
    @Override
    public ResultWrapper<?> update(SysAnnouncementModel model) {
        super.demoError();
        IService.update(model);
        return ResultWrapper.getSuccessResultWrapperByMsg("修改公告成功");
    }

    /**
     * 公告 删除
     * @param id ID
     * @return ResultWrapper
     */
    @Operation(summary = "删除公告数据")
    @PreAuthorize("hasAuthority('system_announcement_delete')")
    @OperateLogger(description = "删除公告数据",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.DELETE, db = true)
    @Override
    public ResultWrapper<?> del(String id){
        super.demoError();
        IService.delete(id);
        return ResultWrapper.getSuccessResultWrapperByMsg("删除公告成功");
    }

    /**
     * 公告 批量删除
     * @param ids ID 数组
     * @return ResultWrapper
     */
    @Operation(summary = "批量删除公告数据")
    @PreAuthorize("hasAuthority('system_announcement_delete')")
    @OperateLogger(description = "批量删除公告数据",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.DELETE, db = true)
    @Override
    public ResultWrapper<?> delAll(String ids){
        super.demoError();
        String[] idArray = Convert.toStrArray(ids);
        IService.deleteAll(idArray);
        return ResultWrapper.getSuccessResultWrapperByMsg("批量删除公告成功");
    }

    /**
     * 发布公告
     * @param id 公告ID
     * @return ResultWrapper
     */
    @Operation(summary = "发布公告")
    @PreAuthorize("hasAuthority('system_announcement_publish')")
    @OperateLogger(description = "发布公告",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.UPDATE, db = true)
    @Override
    public ResultWrapper<?> publish(String id) {
        boolean success = IService.publish(id);
        if(success){
            return ResultWrapper.getSuccessResultWrapperByMsg("发布公告成功");
        }
        return ResultWrapper.getErrorResultWrapper("发布公告失败");
    }

    /**
     * 获取当前有效的公告列表（未过期且已发布）
     * @return ResultWrapper
     */
    @Operation(summary = "获取当前有效的公告列表")
    @Override
    public ResultWrapper<List<SysAnnouncementModel>> getValidAnnouncements() {
        List<SysAnnouncementModel> list = IService.getValidAnnouncements();
        return ResultWrapper.getSuccessResultWrapper(list);
    }

    /**
     * 公告 Excel 导出认证
     *
     * @param type 类型
     * @param request request
     */
    @Operation(summary = "Excel 导出认证")
    @PreAuthorize("hasAnyAuthority('system_announcement_export', 'system_announcement_import')")
    @Override
    public ResultWrapper<String> exportExcelAuth(String type, HttpServletRequest request) {
        Optional<String> certificateOptional =
                super.excelExportAuth(type, SysAnnouncementApi.SUB_TITLE, request);
        if(certificateOptional.isEmpty()){
            return ResultWrapper.getErrorResultWrapper();
        }
        return ResultWrapper.getSuccessResultWrapper(certificateOptional.get());
    }

    /**
     * 公告 Excel 导出
     * @param response response
     */
    @Operation(summary = "导出Excel")
    @PreAuthorize("hasAuthority('system_announcement_export')")
    @OperateLogger(description = "导出Excel",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.SELECT, db = true)
    @Override
    public void exportExcel(String certificate, HttpServletResponse response) {
        super.excelExport(certificate, response);
    }

    /**
     * 公告 Excel 导入
     * @param request 文件流 request
     * @return ResultWrapper
     */
    @Operation(summary = "导入Excel")
    @PreAuthorize("hasAuthority('system_announcement_import')")
    @OperateLogger(description = "公告 Excel 导入",
            module = ModuleEnum.MODULE_SYSTEM, operationType = OperationTypeEnum.INSERT, db = true)
    @Override
    public ResultWrapper<?> importExcel(MultipartHttpServletRequest request) {
        return super.importExcel(request);
    }

}
