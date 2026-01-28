import apiClient from './apiClient';

export const loginApi = async (email, password) => {
  const response = await apiClient.post(`/public/login`, {
    email,
    password,
  });
  return response.data;
};

export const getLeaveBalance = async () => {
  const response = await apiClient.get('/leave-balance/show');
  return response.data;
};

export const getLeaveRequests = async () => {
  const response = await apiClient.get('leaves/show');
  return response.data;
};

export const createLeaveRequest = async payLoad => {
  const response = await apiClient.post('/leaves/request', payLoad);
  return response.data;
};

export const getProfile = async () => {
  const responce = await apiClient.get('/employees/profile');
  return responce.data;
};

export const changePassword = async ({ currentPassword, newPassword }) => {
  const response = await apiClient.patch('/employees/change-password', {
    currentPassword,
    newPassword,
  });
  return response.data;
};

export const createEmployee = async payLoad => {
  console.log(`Payload :`);
  console.log(payLoad);

  const response = await apiClient.post('/employees/add', payLoad, {
    headers: { 'Content-Type': 'application/json' },
  });

  return response.data;
};

export const getAllEmployee = async () => {
  const response = await apiClient.get('/employees');
  return response.data;
};

export const getAllManager = async () => {
  const response = await apiClient.get('/employees/manager');
  return response.data;
};

export const getPendingLeavesForHr = async () => {
  const response = await apiClient.get(`/leaves/pending`);
  return response.data;
};

export const getPendingLeavesForHod = async () => {
  const response = await apiClient.get(`/leaves/pending/hod`);
  return response.data;
};

export const approveLeave = async (payLoad, userRole) => {
  const action = userRole === 'HOD' ? 'approve-hod' : 'approve-hr';

  const response = await apiClient.post(`/leaves/${action}`, payLoad);
  return response.data;
};

export const getEmployeeDetailById = async id => {
  const response = await apiClient.get(`/employees/${id}/details`);
  return response.data;
};

export const getSalarySlips = async () => {
  const response = await apiClient.get('/salary-slip/get');
  return response.data;
};

export const getMonthlyReport = async (selectedMonth, selectedYear) => {
  const response = await apiClient.get(
    `/leaves/report?month=${selectedMonth}&year=${selectedYear}`,
  );
  return response.data;
};

export const cancelLeave = async id => {
  const response = await apiClient.get(`/leaves/cancel/${id}`);
  return response.data;
};

export const editMyProfile = async profileData => {
  const response = await apiClient.patch('/employees/me/profile', profileData);
  return response.data;
};
