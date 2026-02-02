package com.Backend.Management.App.bootstrap;

import com.Backend.Management.App.model.LeavePolicy;
import com.Backend.Management.App.model.LeaveType;
import com.Backend.Management.App.repository.LeavePolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Profile("!test")
@Order(1) // ✅ MUST run first
public class LeavePolicyInitializer implements ApplicationRunner {

    private final LeavePolicyRepository leavePolicyRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        // Prevent duplicate seeding
        if (leavePolicyRepository.count() > 0) {
            return;
        }

        LeavePolicy casual = new LeavePolicy(null, LeaveType.CL, true, 15);
        LeavePolicy sick = new LeavePolicy(null, LeaveType.SL, true, 15);
        LeavePolicy unpaid = new LeavePolicy(null, LeaveType.LWP, false, 30);
        LeavePolicy pl = new LeavePolicy(null, LeaveType.PL, true, 0);

        leavePolicyRepository.saveAll(List.of(
                casual,
                sick,
                unpaid,
                pl
        ));

        System.out.println("✅ Leave policies seeded");
    }
}
