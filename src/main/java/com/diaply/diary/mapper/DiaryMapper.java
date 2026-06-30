package com.diaply.diary.mapper;

import com.diaply.diary.entity.Diary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DiaryMapper {

  /** 그룹 피드: 그룹 소속 전체 회원 일기 최신순 (페이지네이션) */
  List<Diary> findGroupFeed(@Param("groupId") String groupId,
                            @Param("limit") int limit,
                            @Param("offset") int offset);
}
