package com.yuanxian.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.domain.YxPost;
import com.yuanxian.system.mapper.YxPostMapper;
import com.yuanxian.system.mapper.YxUserPostMapper;
import com.yuanxian.system.service.IYxPostService;

/**
 * 岗位信息 服务层处理
 * 
 * @author yuanxian
 */
@Service
public class YxPostServiceImpl implements IYxPostService
{
    @Autowired
    private YxPostMapper postMapper;

    @Autowired
    private YxUserPostMapper userPostMapper;

    /**
     * 查询岗位信息集合
     * 
     * @param post 岗位信息
     * @return 岗位信息集合
     */
    @Override
    public List<YxPost> selectPostList(YxPost post)
    {
        return postMapper.selectPostList(post);
    }

    /**
     * 查询所有岗位
     * 
     * @return 岗位列表
     */
    @Override
    public List<YxPost> selectPostAll()
    {
        return postMapper.selectPostAll();
    }

    /**
     * 通过岗位ID查询岗位信息
     * 
     * @param postId 岗位ID
     * @return 角色对象信息
     */
    @Override
    public YxPost selectPostById(Long postId)
    {
        return postMapper.selectPostById(postId);
    }

    /**
     * 根据用户ID获取岗位选择框列表
     * 
     * @param userId 用户ID
     * @return 选中岗位ID列表
     */
    @Override
    public List<Long> selectPostListByUserId(Long userId)
    {
        return postMapper.selectPostListByUserId(userId);
    }

    /**
     * 校验岗位名称是否唯一
     * 
     * @param post 岗位信息
     * @return 结果
     */
    @Override
    public String checkPostNameUnique(YxPost post)
    {
        Long postId = YxStringUtils.isNull(post.getPostId()) ? -1L : post.getPostId();
        YxPost info = postMapper.checkPostNameUnique(post.getPostName());
        if (YxStringUtils.isNotNull(info) && info.getPostId().longValue() != postId.longValue())
        {
            return YxUserConstants.NOT_UNIQUE;
        }
        return YxUserConstants.UNIQUE;
    }

    /**
     * 校验岗位编码是否唯一
     * 
     * @param post 岗位信息
     * @return 结果
     */
    @Override
    public String checkPostCodeUnique(YxPost post)
    {
        Long postId = YxStringUtils.isNull(post.getPostId()) ? -1L : post.getPostId();
        YxPost info = postMapper.checkPostCodeUnique(post.getPostCode());
        if (YxStringUtils.isNotNull(info) && info.getPostId().longValue() != postId.longValue())
        {
            return YxUserConstants.NOT_UNIQUE;
        }
        return YxUserConstants.UNIQUE;
    }

    /**
     * 通过岗位ID查询岗位使用数量
     * 
     * @param postId 岗位ID
     * @return 结果
     */
    @Override
    public int countUserPostById(Long postId)
    {
        return userPostMapper.countUserPostById(postId);
    }

    /**
     * 删除岗位信息
     * 
     * @param postId 岗位ID
     * @return 结果
     */
    @Override
    public int deletePostById(Long postId)
    {
        return postMapper.deletePostById(postId);
    }

    /**
     * 批量删除岗位信息
     * 
     * @param postIds 需要删除的岗位ID
     * @return 结果
     */
    @Override
    public int deletePostByIds(Long[] postIds)
    {
        for (Long postId : postIds)
        {
            YxPost post = selectPostById(postId);
            if (countUserPostById(postId) > 0)
            {
                throw new YxServiceException(String.format("%1$s已分配,不能删除", post.getPostName()));
            }
        }
        return postMapper.deletePostByIds(postIds);
    }

    /**
     * 新增保存岗位信息
     * 
     * @param post 岗位信息
     * @return 结果
     */
    @Override
    public int insertPost(YxPost post)
    {
        return postMapper.insertPost(post);
    }

    /**
     * 修改保存岗位信息
     * 
     * @param post 岗位信息
     * @return 结果
     */
    @Override
    public int updatePost(YxPost post)
    {
        return postMapper.updatePost(post);
    }
}
