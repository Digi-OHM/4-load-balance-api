package com.take.loadbalance.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.core.io.Resource;

@Setter
@Getter
public class FileDTO {
    private Resource resource;
    private String contentType;
    private String fileName;
}
