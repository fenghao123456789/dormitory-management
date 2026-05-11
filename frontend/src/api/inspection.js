import request from '../utils/api';

// 检查计划 API

export const getInspectionPlans = (params) => {
  return request.get('/inspection-plans', { params });
};

export const getInspectionPlan = (id) => {
  return request.get(`/inspection-plans/${id}`);
};

export const createInspectionPlan = (data) => {
  return request.post('/inspection-plans', data);
};

export const updateInspectionPlan = (id, data) => {
  return request.put(`/inspection-plans/${id}`, data);
};

export const deleteInspectionPlan = (id) => {
  return request.delete(`/inspection-plans/${id}`);
};

export const startInspectionPlan = (id) => {
  return request.put(`/inspection-plans/${id}/start`);
};

export const completeInspectionPlan = (id) => {
  return request.put(`/inspection-plans/${id}/complete`);
};

// 检查记录 API

export const getInspectionRecords = (params) => {
  return request.get('/inspection-records', { params });
};

export const getInspectionRecord = (id) => {
  return request.get(`/inspection-records/${id}`);
};

export const createInspectionRecord = (data) => {
  return request.post('/inspection-records', data);
};

export const updateInspectionRecord = (id, data) => {
  return request.put(`/inspection-records/${id}`, data);
};

export const deleteInspectionRecord = (id) => {
  return request.delete(`/inspection-records/${id}`);
};

// 获取房间检查历史
export const getRoomInspectionHistory = (roomId) => {
  return request.get(`/inspection-records/room/${roomId}`);
};

// 获取待整改记录
export const getPendingRectifications = () => {
  return request.get('/inspection-records/pending-rectification');
};

// 提交整改
export const submitRectification = (id, data) => {
  return request.put(`/inspection-records/${id}/rectification`, data);
};

// 核实整改
export const verifyRectification = (id, data) => {
  return request.put(`/inspection-records/${id}/verify`, data);
};