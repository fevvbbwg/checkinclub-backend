package com.checkinclub.checkinclub_back.service;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.vehicle.VehicleLevel;
import com.checkinclub.checkinclub_back.domain.vehicle.VehicleUpgradeResult;
import com.checkinclub.checkinclub_back.domain.vehicle.VehicleUpgradedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VehicleUpgradeService {

    private final ApplicationEventPublisher eventPublisher;

    public VehicleUpgradeResult checkAndUpgrade(User user) {
        // 1. 현재 누적 exp 기준 적정 레벨 계산
        VehicleLevel newLevel = VehicleLevel.getLevelByExp(user.getExp());

        // 2. 계산된 레벨이 현재 레벨보다 높지 않으면 레벨업 안 함 (종료)
        if (newLevel.getLevel() <= user.getVehicleLevel()) {
            return VehicleUpgradeResult.notUpgraded(user.getVehicleLevel(), user.getVehicleName());
        }

        // 3. 레벨업 조건 충족 시 기존 레벨 백업 후 엔티티 업데이트
        int oldLevel = user.getVehicleLevel();
        user.updateVehicleInfo(newLevel.getLevel(), newLevel.getVehicleName());

        // 4. 차량 업그레이드 스프링 이벤트 발행
        eventPublisher.publishEvent(
                new VehicleUpgradedEvent(
                        user.getId(),
                        oldLevel,
                        newLevel.getLevel(),
                        newLevel.getVehicleName()
                )
        );

        return VehicleUpgradeResult.upgraded(newLevel.getLevel(), newLevel.getVehicleName());
    }
}