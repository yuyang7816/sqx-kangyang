package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.bo.AppUpdateProfileBO;
import com.sqx.app.base.user.domain.bo.BindCommunityBO;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ForgetPasswordBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.RealnameAuditBO;
import com.sqx.app.base.user.domain.bo.RealnameSubmitBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.bo.UpsertStaffBO;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.enums.UserStatus;
import com.sqx.app.base.user.enums.UserType;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.service.UserService;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.app.communitybase.building.db.service.IBuildingService;
import com.sqx.app.communitybase.building.domain.entity.Building;
import com.sqx.app.communitybase.room.db.service.IRoomService;
import com.sqx.app.communitybase.room.domain.entity.Room;
import com.sqx.app.consultation.db.service.IDoctorService;
import com.sqx.app.consultation.domain.entity.Doctor;
import com.sqx.app.health.db.service.IHealthProfileService;
import com.sqx.app.health.domain.entity.HealthProfile;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.common.core.domain.Result;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 用户服务
 */
@Service
public class UserServiceImpl implements UserService {

    private static final String[] REALNAME_STATUS_TEXT = {"未认证", "待审核", "已通过", "已驳回"};

    @Resource
    private IUserService iUserService;
    @Resource
    private VerifyCodeService verifyCodeService;
    @Resource
    private ICommunityService iCommunityService;
    @Resource
    private IBuildingService iBuildingService;
    @Resource
    private IRoomService iRoomService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private IHealthProfileService iHealthProfileService;
    @Resource
    private IDoctorService iDoctorService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;

    @Override
    public Result<UserVo> info(Long userId) {
        UserEntity userEntity = iUserService.getById(userId);
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        UserVo vo = new UserVo();
        BeanUtils.copyProperties(userEntity, vo);
        fillCommunityInfo(vo);
        fillRealnameStatusText(vo);
        fillDoctorLink(vo);
        maskSensitiveFields(vo);
        return Result.success(vo);
    }

    private void fillDoctorLink(UserVo vo) {
        if (vo.getUserId() == null) {
            return;
        }
        Doctor doctor = iDoctorService.getOne(new QueryWrapper<Doctor>().lambda()
                .eq(Doctor::getUserId, vo.getUserId())
                .last("LIMIT 1"));
        if (doctor != null) {
            vo.setDoctorId(doctor.getId());
            vo.setDoctorName(doctor.getName());
        }
    }

    private void fillCommunityInfo(UserVo vo) {
        if (Objects.nonNull(vo.getCommunityId())) {
            Community community = iCommunityService.getById(vo.getCommunityId());
            if (Objects.nonNull(community)) {
                vo.setCommunityName(community.getCommunityName());
                vo.setCommunityCode(community.getCommunityCode());
                vo.setCommunityLogo(community.getLogo());
            }
        }
        if (Objects.nonNull(vo.getStaffCommunityId())) {
            Community staffCommunity = iCommunityService.getById(vo.getStaffCommunityId());
            if (Objects.nonNull(staffCommunity)) {
                vo.setStaffCommunityName(staffCommunity.getCommunityName());
            }
        }
        if (Objects.nonNull(vo.getBuildingId())) {
            Building building = iBuildingService.getById(vo.getBuildingId());
            if (Objects.nonNull(building)) {
                vo.setBuildingName(building.getBuildingName());
            }
        }
        if (Objects.nonNull(vo.getRoomId())) {
            Room room = iRoomService.getById(vo.getRoomId());
            if (Objects.nonNull(room)) {
                vo.setRoomNo(room.getRoomNo());
            }
        }
    }

    private void fillRealnameStatusText(UserVo vo) {
        Integer status = vo.getRealnameStatus();
        if (status == null) {
            status = 0;
        }
        if (status >= 0 && status < REALNAME_STATUS_TEXT.length) {
            vo.setRealnameStatusText(REALNAME_STATUS_TEXT[status]);
        }
    }

    private void maskSensitiveFields(UserVo vo) {
        vo.setPassword(null);
        if (StringUtils.isNotBlank(vo.getIdCard()) && vo.getIdCard().length() >= 8) {
            vo.setIdCard(vo.getIdCard().substring(0, 4) + "**********" + vo.getIdCard().substring(vo.getIdCard().length() - 4));
        }
    }

    @Override
    public Result<Void> forgetPassword(ForgetPasswordBO forgetPasswordBO) {
        UserEntity userEntity = iUserService.getById(forgetPasswordBO.getUserId());
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        if (!verifyCodeService.verify(userEntity.getPhone(), forgetPasswordBO.getCode())) {
            throw new BizException(AppError.VERIFY_CODE_ERROR);
        }

        iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, forgetPasswordBO.getUserId())
                .set(UserEntity::getPassword, DigestUtils.md5Hex(forgetPasswordBO.getPassword()))
        );

        return Result.success();
    }

    @Override
    public Page<UserEntity> list(ListUserBO listUserBO) {
        Page<UserEntity> initPage = PageUtil.initPage(listUserBO.getPage(), listUserBO.getLimit());

        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .like(StringUtils.isNotBlank(listUserBO.getPhone()), UserEntity::getPhone, listUserBO.getPhone())
                .like(StringUtils.isNotBlank(listUserBO.getUsername()), UserEntity::getUserName, listUserBO.getUsername())
                .eq(Objects.nonNull(listUserBO.getStatus()), UserEntity::getStatus, listUserBO.getStatus())
                .eq(Objects.nonNull(listUserBO.getUserType()), UserEntity::getUserType, listUserBO.getUserType())
                .eq(Objects.nonNull(listUserBO.getRealnameStatus()), UserEntity::getRealnameStatus, listUserBO.getRealnameStatus())
                .eq(Objects.nonNull(listUserBO.getCommunityId()), UserEntity::getCommunityId, listUserBO.getCommunityId())
                .eq(Objects.nonNull(listUserBO.getStaffCommunityId()), UserEntity::getStaffCommunityId, listUserBO.getStaffCommunityId())
                .eq(Objects.nonNull(listUserBO.getIsServiceStaff()), UserEntity::getIsServiceStaff, listUserBO.getIsServiceStaff())
                .orderByDesc(UserEntity::getCreateTime);

        return iUserService.page(initPage, queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(UpdateUserBO updateUserBO) {
        UserEntity exists = iUserService.getById(updateUserBO.getUserId());
        if (Objects.isNull(exists)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        if (StringUtils.isNotBlank(updateUserBO.getPhone())
                && !Objects.equals(updateUserBO.getPhone(), exists.getPhone())) {
            long count = iUserService.count(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, updateUserBO.getPhone())
                    .ne(UserEntity::getUserId, updateUserBO.getUserId()));
            if (count > 0) {
                throw new BizException(AppError.PHONE_REGISTERED);
            }
        }
        if (updateUserBO.getCommunityId() != null) {
            Community community = iCommunityService.getById(updateUserBO.getCommunityId());
            if (community == null) {
                throw new BizException("生活社区不存在");
            }
        }
        if (updateUserBO.getStaffCommunityId() != null) {
            Community staffCommunity = iCommunityService.getById(updateUserBO.getStaffCommunityId());
            if (staffCommunity == null) {
                throw new BizException("工作社区不存在");
            }
        }
        UserEntity userEntity = new UserEntity();
        BeanUtils.copyProperties(updateUserBO, userEntity);
        iUserService.updateById(userEntity);
        syncDoctorLink(updateUserBO);
    }

    /** 同步医生档案与用户绑定：勾选医生时自动绑定已有档案，没有则新建；取消则解绑 */
    private void syncDoctorLink(UpdateUserBO bo) {
        Long userId = bo.getUserId();
        Integer isDoctor = bo.getIsDoctor();
        if (isDoctor != null && isDoctor == 0) {
            Doctor bound = iDoctorService.getOne(new QueryWrapper<Doctor>().lambda()
                    .eq(Doctor::getUserId, userId)
                    .last("LIMIT 1"));
            if (bound != null) {
                iDoctorService.update(new LambdaUpdateWrapper<Doctor>()
                        .eq(Doctor::getId, bound.getId())
                        .set(Doctor::getUserId, null));
            }
            return;
        }
        if (isDoctor != null && isDoctor != 1) {
            return;
        }

        // 已绑定同一人则保持
        Doctor existing = iDoctorService.getOne(new QueryWrapper<Doctor>().lambda()
                .eq(Doctor::getUserId, userId)
                .last("LIMIT 1"));
        if (existing != null) {
            if (bo.getDoctorId() != null && !Objects.equals(bo.getDoctorId(), existing.getId())) {
                // 兼容显式指定其他档案时切换绑定
                bindUserToDoctor(userId, bo.getDoctorId());
            }
            return;
        }

        if (bo.getDoctorId() != null) {
            bindUserToDoctor(userId, bo.getDoctorId());
            return;
        }

        // 没有医生档案则自动新建并绑定
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        Long communityId = user.getCommunityId() != null ? user.getCommunityId() : user.getStaffCommunityId();
        if (communityId == null) {
            throw new BizException("标记为医生前请先设置生活社区或工作社区");
        }
        Doctor created = new Doctor();
        created.setDoctorCode("DC" + GenUtil.genOrderNo());
        created.setCommunityId(communityId);
        created.setName(StringUtils.defaultIfBlank(user.getRealName(),
                StringUtils.defaultIfBlank(user.getUserName(), user.getPhone())));
        created.setUserId(userId);
        created.setStatus(1);
        // 挂号费/分成留空，预约时跟随系统全局默认
        iDoctorService.save(created);
    }

    private void bindUserToDoctor(Long userId, Long doctorId) {
        Doctor target = iDoctorService.getById(doctorId);
        if (target == null) {
            throw new BizException("医生档案不存在");
        }
        if (target.getUserId() != null && !Objects.equals(target.getUserId(), userId)) {
            throw new BizException("该医生档案已绑定其他用户");
        }
        Doctor old = iDoctorService.getOne(new QueryWrapper<Doctor>().lambda()
                .eq(Doctor::getUserId, userId)
                .last("LIMIT 1"));
        if (old != null && !Objects.equals(old.getId(), target.getId())) {
            iDoctorService.update(new LambdaUpdateWrapper<Doctor>()
                    .eq(Doctor::getId, old.getId())
                    .set(Doctor::getUserId, null));
        }
        iDoctorService.update(new LambdaUpdateWrapper<Doctor>()
                .eq(Doctor::getId, target.getId())
                .set(Doctor::getUserId, userId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateProfile(Long userId, AppUpdateProfileBO bo) {
        UserEntity exists = iUserService.getById(userId);
        if (Objects.isNull(exists)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        LambdaUpdateWrapper<UserEntity> uw = new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, userId);

        boolean changed = false;
        if (bo.getUserName() != null) {
            String name = StringUtils.trimToEmpty(bo.getUserName());
            if (StringUtils.isBlank(name)) {
                throw new BizException("名称不能为空");
            }
            uw.set(UserEntity::getUserName, name);
            changed = true;
        }
        if (bo.getAvatar() != null) {
            uw.set(UserEntity::getAvatar, StringUtils.trimToNull(bo.getAvatar()));
            changed = true;
        }
        if (bo.getSex() != null) {
            uw.set(UserEntity::getSex, bo.getSex());
            changed = true;
        }
        if (bo.getAge() != null) {
            uw.set(UserEntity::getAge, bo.getAge());
            changed = true;
        }
        if (bo.getPhone() != null) {
            String phone = StringUtils.trimToEmpty(bo.getPhone());
            if (StringUtils.isBlank(phone)) {
                throw new BizException("手机号不能为空");
            }
            if (!phone.equals(exists.getPhone())) {
                long count = iUserService.count(new LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getPhone, phone)
                        .ne(UserEntity::getUserId, userId));
                if (count > 0) {
                    throw new BizException(AppError.PHONE_REGISTERED);
                }
                uw.set(UserEntity::getPhone, phone);
                changed = true;
            }
        }

        if (!changed) {
            return;
        }
        iUserService.update(uw);
        syncHealthProfileIdentity(userId, bo, exists);
    }

    /** 个人资料变更后，同步姓名/年龄/性别/电话到健康档案空字段或对应身份字段 */
    private void syncHealthProfileIdentity(Long userId, AppUpdateProfileBO bo, UserEntity before) {
        HealthProfile profile = iHealthProfileService.getOne(new LambdaQueryWrapper<HealthProfile>()
                .eq(HealthProfile::getUserId, userId));
        if (profile == null) {
            return;
        }
        boolean dirty = false;
        if (bo.getUserName() != null) {
            String name = StringUtils.trimToEmpty(bo.getUserName());
            if (StringUtils.isNotBlank(name)
                    && !isPhoneLikeProfileName(name, before.getPhone())
                    && (StringUtils.isBlank(profile.getName())
                    || isPhoneLikeProfileName(profile.getName(), before.getPhone())
                    || StringUtils.equals(profile.getName(), before.getUserName())
                    || StringUtils.equals(profile.getName(), before.getRealName()))) {
                profile.setName(name);
                dirty = true;
            }
        }
        if (bo.getAge() != null && (profile.getAge() == null || Objects.equals(profile.getAge(), before.getAge()))) {
            profile.setAge(bo.getAge());
            dirty = true;
        }
        if (bo.getSex() != null) {
            String gender = bo.getSex() == 2 ? "女" : "男";
            String beforeGender = before.getSex() == null ? null : (before.getSex() == 2 ? "女" : "男");
            // 档案性别为空、或仍与旧个人资料一致、或个人资料此前未设性别（档案可能是默认男）→ 同步
            if (StringUtils.isBlank(profile.getGender())
                    || beforeGender == null
                    || Objects.equals(profile.getGender(), beforeGender)) {
                profile.setGender(gender);
                dirty = true;
            }
        }
        if (bo.getPhone() != null) {
            String phone = StringUtils.trimToEmpty(bo.getPhone());
            if (StringUtils.isNotBlank(phone)
                    && (StringUtils.isBlank(profile.getContactPhone())
                    || StringUtils.equals(profile.getContactPhone(), before.getPhone()))) {
                profile.setContactPhone(phone);
                dirty = true;
            }
        }
        if (dirty) {
            iHealthProfileService.updateById(profile);
        }
    }

    private boolean isPhoneLikeProfileName(String name, String phone) {
        if (StringUtils.isBlank(name)) {
            return false;
        }
        String trimmed = name.trim();
        if (StringUtils.isNotBlank(phone) && trimmed.equals(phone.trim())) {
            return true;
        }
        return trimmed.matches("^1[3-9]\\d{9}$");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(DeleteUserBO deleteUserBO) {
        iUserService.removeById(deleteUserBO.getUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void submitRealname(Long userId, RealnameSubmitBO realnameSubmitBO) {
        UserEntity userEntity = iUserService.getById(userId);
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        Integer status = userEntity.getRealnameStatus();
        if (status != null && (status == 1 || status == 2)) {
            throw new BizException(AppError.REALNAME_ALREADY_SUBMITTED);
        }

        iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, userId)
                .set(UserEntity::getRealName, realnameSubmitBO.getName())
                .set(UserEntity::getIdCard, realnameSubmitBO.getIdCard())
                .set(UserEntity::getIdCardFront, realnameSubmitBO.getIdFront())
                .set(UserEntity::getIdCardBack, realnameSubmitBO.getIdBack())
                .set(UserEntity::getRealnameStatus, 1)
                .set(UserEntity::getRealnameRejectReason, null)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void auditRealname(RealnameAuditBO realnameAuditBO) {
        UserEntity userEntity = iUserService.getById(realnameAuditBO.getUserId());
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        if (userEntity.getRealnameStatus() == null || userEntity.getRealnameStatus() != 1) {
            throw new BizException(AppError.REALNAME_NOT_PENDING);
        }
        if (realnameAuditBO.getRealnameStatus() == 3 && StringUtils.isBlank(realnameAuditBO.getRejectReason())) {
            throw new BizException("驳回时必须填写原因");
        }

        iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, realnameAuditBO.getUserId())
                .set(UserEntity::getRealnameStatus, realnameAuditBO.getRealnameStatus())
                .set(UserEntity::getRealnameRejectReason, realnameAuditBO.getRejectReason())
        );

        notificationTemplateService.sendRealnameAuditResult(
                realnameAuditBO.getUserId(),
                realnameAuditBO.getRealnameStatus(),
                realnameAuditBO.getRejectReason());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void bindCommunity(Long userId, BindCommunityBO bindCommunityBO) {
        Community community = iCommunityService.getById(bindCommunityBO.getCommunityId());
        if (Objects.isNull(community)) {
            throw new BizException(AppError.COMMUNITY_NOT_FOUND);
        }
        if (Objects.nonNull(bindCommunityBO.getBuildingId())) {
            Building building = iBuildingService.getById(bindCommunityBO.getBuildingId());
            if (Objects.isNull(building) || !building.getCommunityId().equals(bindCommunityBO.getCommunityId())) {
                throw new BizException(AppError.BUILDING_NOT_FOUND);
            }
        }
        if (Objects.nonNull(bindCommunityBO.getRoomId())) {
            Room room = iRoomService.getById(bindCommunityBO.getRoomId());
            if (Objects.isNull(room) || !room.getCommunityId().equals(bindCommunityBO.getCommunityId())) {
                throw new BizException(AppError.ROOM_NOT_FOUND);
            }
        }

        iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, userId)
                .set(UserEntity::getCommunityId, bindCommunityBO.getCommunityId())
                .set(UserEntity::getBuildingId, bindCommunityBO.getBuildingId())
                .set(UserEntity::getRoomId, bindCommunityBO.getRoomId())
        );
    }

    @Override
    public List<UserEntity> listStaff(Long communityId) {
        return iUserService.list(new QueryWrapper<UserEntity>().lambda()
                .eq(UserEntity::getIsServiceStaff, 1)
                .eq(UserEntity::getStatus, 1)
                .eq(communityId != null, UserEntity::getStaffCommunityId, communityId)
                .orderByDesc(UserEntity::getUserId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UserEntity upsertStaff(UpsertStaffBO bo) {
        String phone = StringUtils.trimToEmpty(bo.getPhone());
        Community community = iCommunityService.getById(bo.getStaffCommunityId());
        if (community == null) {
            throw new BizException("工作社区不存在");
        }

        UserEntity user = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getPhone, phone)
                .last("LIMIT 1"));

        String userName = StringUtils.trimToNull(bo.getUserName());
        if (userName == null) {
            userName = phone;
        }

        if (user != null) {
            // 只写工作社区，不覆盖居民可切换的 community_id
            iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                    .eq(UserEntity::getUserId, user.getUserId())
                    .set(UserEntity::getIsServiceStaff, 1)
                    .set(UserEntity::getStaffCommunityId, bo.getStaffCommunityId())
                    .set(UserEntity::getStatus, 1)
                    .set(UserEntity::getUserName, userName));
            user = iUserService.getById(user.getUserId());
            ensureStaffSideAccounts(user.getUserId());
            return user;
        }

        UserEntity created = new UserEntity();
        created.setPhone(phone);
        created.setUserName(userName);
        created.setStatus(UserStatus.ENABLE.getCode());
        created.setUserType(UserType.USER.getCode());
        created.setIsVip(0);
        created.setIsServiceStaff(1);
        created.setStaffCommunityId(bo.getStaffCommunityId());
        // 新账号可顺带给生活社区同值，便于登录后浏览；之后居民切换只改 community_id
        created.setCommunityId(bo.getStaffCommunityId());
        created.setPlatform("admin");
        created.setInvitationCode(GenUtil.genInviteCode(phone));
        iUserService.save(created);
        ensureStaffSideAccounts(created.getUserId());
        return created;
    }

    /** 新建员工时补齐钱包/分销账户，避免后续履约链路空账户 */
    private void ensureStaffSideAccounts(Long userId) {
        if (userId == null) {
            return;
        }
        long walletCount = iUserWalletService.count(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId));
        if (walletCount == 0) {
            UserWallet wallet = new UserWallet();
            wallet.setUserId(userId);
            wallet.setAmount(java.math.BigDecimal.ZERO);
            iUserWalletService.save(wallet);
        }
        long commissionCount = iReferralUserCommissionService.count(new LambdaQueryWrapper<ReferralUserCommission>()
                .eq(ReferralUserCommission::getUserId, userId));
        if (commissionCount == 0) {
            ReferralUserCommission commission = new ReferralUserCommission();
            commission.setUserId(userId);
            commission.setCommission(java.math.BigDecimal.ZERO);
            iReferralUserCommissionService.save(commission);
        }
    }
}
