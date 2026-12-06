package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.BlogResponse;
import com.groove33.backend.dto.response.BlogSummaryResponse;
import com.groove33.backend.entity.BlogParagraph;
import com.groove33.backend.entity.BlogPost;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BlogMapper {

    @Mapping(target = "author", source = "authorName")
    @Mapping(target = "relatedProductId", source = "relatedProduct.id")
    @Mapping(target = "relatedProductSlug", source = "relatedProduct.slug")
    BlogSummaryResponse toSummary(BlogPost post);

    @Mapping(target = "author", source = "authorName")
    @Mapping(target = "relatedProductId", source = "relatedProduct.id")
    @Mapping(target = "relatedProductSlug", source = "relatedProduct.slug")
    @Mapping(target = "content", expression = "java(paragraphs(post))")
    BlogResponse toResponse(BlogPost post);

    default List<String> paragraphs(BlogPost post) {
        return post.getParagraphs().stream().map(BlogParagraph::getBody).toList();
    }
}
