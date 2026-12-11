import request from '@/utils/request'

// 查询定时任务列表
export function listJob(query) {
  return request({ url: '/monitor/job/list', method: 'get', params: query })
}

// 查询定时任务详细
export function getJob(jobId) {
  return request({ url: '/monitor/job/' + jobId, method: 'get' })
}

// 新增定时任务
export function addJob(data) {
  return request({ url: '/monitor/job', method: 'post', data })
}

// 修改定时任务
export function updateJob(data) {
  return request({ url: '/monitor/job', method: 'put', data })
}

// 定时任务状态修改
export function changeJobStatus(jobId, status) {
  return request({ url: '/monitor/job/changeStatus', method: 'put', data: { jobId, status } })
}

// 定时任务立即执行一次
export function runJob(jobId, jobGroup) {
  return request({ url: '/monitor/job/run', method: 'put', data: { jobId, jobGroup } })
}

// 删除定时任务
export function delJob(jobId) {
  return request({ url: '/monitor/job/' + jobId, method: 'delete' })
}

// 查询任务日志列表
export function listJobLog(query) {
  return request({ url: '/monitor/jobLog/list', method: 'get', params: query })
}

// 删除任务日志
export function delJobLog(jobLogId) {
  return request({ url: '/monitor/jobLog/' + jobLogId, method: 'delete' })
}

// 清空任务日志
export function cleanJobLog() {
  return request({ url: '/monitor/jobLog/clean', method: 'delete' })
}
