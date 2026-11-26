package com.sqx.app.staff.support;

import com.sqx.app.base.user.domain.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StaffContext {
    private final UserEntity user;
    private final Long communityId;
}
