package com.cjh.mineaicodemother.mapper;

import com.mybatisflex.core.BaseMapper;
import com.cjh.mineaicodemother.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 映射层。
 *
 * @author <a href="https://github.com/cjh3176">cjh</a>
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}
