package com.cjh.mineaicodemother.mapper;

import com.mybatisflex.core.BaseMapper;
import com.cjh.mineaicodemother.model.entity.ChatHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 对话历史 映射层。
 *
 * @author <a href="https://github.com/cjh3176">cjh</a>
 */

@Mapper
public interface ChatHistoryMapper extends BaseMapper<ChatHistory> {

}
