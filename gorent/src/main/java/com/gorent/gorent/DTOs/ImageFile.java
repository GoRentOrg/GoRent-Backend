package com.gorent.gorent.DTOs;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;

public record ImageFile(Resource resource, MediaType mediaType) {

}
