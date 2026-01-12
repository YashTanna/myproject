package com.Backend.Management.App.repository;

import com.Backend.Management.App.model.LeavePolicy;
import com.Backend.Management.App.model.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeavePolicyRepository extends JpaRepository<LeavePolicy,Long> {

    public LeavePolicy findByLeaveType(LeaveType type);

}
