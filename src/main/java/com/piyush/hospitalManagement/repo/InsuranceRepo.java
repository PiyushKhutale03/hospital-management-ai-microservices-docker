package com.piyush.hospitalManagement.repo;

import com.piyush.hospitalManagement.model.Insurance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsuranceRepo extends JpaRepository<Insurance,Long> {
}
