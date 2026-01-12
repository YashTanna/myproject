package com.Backend.Management.App.service;

import com.Backend.Management.App.model.LeavePolicy;
import com.Backend.Management.App.model.LeaveType;
import com.Backend.Management.App.repository.LeavePolicyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeavePolicyService {

    private final LeavePolicyRepository repo;

    public LeavePolicyService(LeavePolicyRepository repo) {
        this.repo = repo;
    }

    public LeavePolicy createLeavePolicy(LeavePolicy policy){
        return repo.save(policy);
    }

    public List<LeavePolicy> showAllPolicy(){
        return repo.findAll();
    }

    public LeavePolicy getPolicyByType(LeaveType type){
        return repo.findByLeaveType(type);
    }

}
