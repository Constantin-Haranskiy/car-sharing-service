package com.car.service.core.util;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RestPageImpl<T> extends PagedModel<T> {


    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public RestPageImpl(@JsonProperty("content") List<T> content,
                        @JsonProperty("page") PageMetadata pageMetadata) {
        super(new PageImpl<T>(content,
                PageRequest.of((int) pageMetadata.number(), (int) pageMetadata.size()),
                pageMetadata.totalPages()));

    }

}