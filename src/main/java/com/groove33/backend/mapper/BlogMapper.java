package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.BlogResponse;
import com.groove33.backend.dto.response.BlogSummaryResponse;
import com.groove33.backend.entity.BlogPost;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BlogMapper {

    BlogSummaryResponse toSummary(BlogPost post);

    BlogResponse toResponse(BlogPost post);
}
