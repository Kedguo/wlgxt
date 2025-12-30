package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.Task;
import com.flexiblepayroll.mapper.TaskMapper;
import com.flexiblepayroll.service.TaskService;
import org.springframework.stereotype.Service;

/**
 * 任务Service实现类
 */
@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

}