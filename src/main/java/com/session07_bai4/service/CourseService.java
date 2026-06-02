package com.session07_bai4.service;

import com.session07_bai4.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CourseService {

    public String getCourseById(Long id) {
        if (id == null || id <= 0) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học với id: " + id);
        }
        return "Khóa học Java Spring Boot - ID: " + id;
    }
}
