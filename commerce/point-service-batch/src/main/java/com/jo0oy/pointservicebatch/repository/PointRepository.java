package com.jo0oy.pointservicebatch.repository;

import com.jo0oy.pointservicebatch.domain.Point;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointRepository extends JpaRepository<Point, Long> {
}
