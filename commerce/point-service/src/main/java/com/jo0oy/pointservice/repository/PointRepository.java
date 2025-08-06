package com.jo0oy.pointservice.repository;

import com.jo0oy.pointservice.domain.Point;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointRepository extends JpaRepository<Point, Long> {
}
