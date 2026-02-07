// import React, { useState, useEffect } from 'react';

// import {
//   View,
//   Text,
//   StyleSheet,
//   ScrollView,
//   TouchableOpacity,
//   FlatList,
//   ActivityIndicator,
//   Modal,
//   TextInput,
//   Alert,
// } from 'react-native';

// import MaterialIcons from 'react-native-vector-icons/MaterialIcons';

// import DateTimePicker from '@react-native-community/datetimepicker';

// import { useAuth } from '../auth/AuthContext';

// import { SafeAreaView } from 'react-native-safe-area-context';

// // Import your API functions

// import {
//   getPendingLeavesForHr,
//   approveLeave,
//   getPendingLeavesForHod,
// } from '../api/api';

// const LeaveApprovalScreen = ({ navigation }) => {
//   const { roles, user } = useAuth();

//   const [leaves, setLeaves] = useState([]);

//   const [filteredLeaves, setFilteredLeaves] = useState([]);

//   const [loading, setLoading] = useState(true);

//   const [loadingMore, setLoadingMore] = useState(false);

//   const [refreshing, setRefreshing] = useState(false);

//   const [selectedFilter, setSelectedFilter] = useState('ALL');

//   const [userRole, setUserRole] = useState(null);

//   // Pagination states
//   const [currentPage, setCurrentPage] = useState(0);
//   const [totalPages, setTotalPages] = useState(0);
//   const [hasMore, setHasMore] = useState(true);
//   const pageSize = 10;

//   // Modal states

//   const [showActionModal, setShowActionModal] = useState(false);

//   const [selectedLeave, setSelectedLeave] = useState(null);

//   const [actionType, setActionType] = useState('APPROVE');

//   // Approval states

//   const [approvedFromDate, setApprovedFromDate] = useState(new Date());

//   const [approvedToDate, setApprovedToDate] = useState(new Date());

//   const [showFromDatePicker, setShowFromDatePicker] = useState(false);

//   const [showToDatePicker, setShowToDatePicker] = useState(false);

//   const [comment, setComment] = useState('Approved!!!');

//   const [approvedDays, setApprovedDays] = useState(0);

//   useEffect(() => {
//     if (!roles || roles.length === 0) return;

//     // Calculate it locally so we have the value IMMEDIATELY
//     const currentActiveRole = roles.includes('HOD') ? 'HOD' : 'HR';

//     setUserRole(currentActiveRole);

//     // PASS IT DIRECTLY to the fetch function
//     fetchLeaves(0, true, currentActiveRole);
//   }, [roles]);

//   useEffect(() => {
//     filterLeaves();
//   }, [selectedFilter, leaves]);

//   useEffect(() => {
//     if (approvedFromDate && approvedToDate) {
//       const days = countBusinessDays(approvedFromDate, approvedToDate);

//       setApprovedDays(days);
//     }
//   }, [approvedFromDate, approvedToDate]);

//   const filters =
//     userRole === 'HOD'
//       ? ['ALL', 'HOD_PENDING', 'HOD_APPROVED']
//       : ['ALL', 'HOD_APPROVED', 'HOD_PARTIALLY_APPROVED', 'APPROVED'];

//   const STATUS_PRIORITY = {
//     HOD_APPROVED: 1,
//     HOD_PARTIALLY_APPROVED: 2,
//     HOD_PENDING: 3,
//     APPROVED: 4,
//     REJECTED: 5,
//     HOD_REJECTED: 5,
//   };

//   const fetchLeaves = async (page = 0, isRefresh = false, roles) => {
//     try {
//       if (isRefresh) {
//         setRefreshing(true);
//         setCurrentPage(0);
//         setLeaves([]);
//       } else if (page === 0) {
//         setLoading(true);
//       } else {
//         setLoadingMore(true);
//       }

//       const data =
//         roles === 'HOD'
//           ? await getPendingLeavesForHod(page, pageSize)
//           : await getPendingLeavesForHr(page, pageSize);

//       console.log('Leave Requests Response: ', data);

//       const enrichedData = data.content.map(leave => ({
//         ...leave,
//         employeeCode: `EMP${String(leave.employeeId).padStart(3, '0')}`,
//         department: leave.department || 'IT',
//       }));

//       const sortedLeaves = enrichedData.sort((a, b) => {
//         const statusDiff =
//           (STATUS_PRIORITY[a.status] || 99) - (STATUS_PRIORITY[b.status] || 99);

//         if (statusDiff !== 0) return statusDiff;

//         return new Date(b.requestedAt) - new Date(a.requestedAt);
//       });

//       if (isRefresh || page === 0) {
//         setLeaves(sortedLeaves);
//       } else {
//         setLeaves(prevLeaves => [...prevLeaves, ...sortedLeaves]);
//       }

//       setTotalPages(data.totalPages);
//       setCurrentPage(data.number);
//       setHasMore(!data.last);
//     } catch (error) {
//       console.error('Error fetching leaves:', error);

//       Alert.alert('Error', 'Failed to load leave requests');
//     } finally {
//       setLoading(false);
//       setLoadingMore(false);
//       setRefreshing(false);
//     }
//   };

//   const handleLoadMore = () => {
//     if (!loadingMore && hasMore && !refreshing) {
//       fetchLeaves(currentPage + 1, false);
//     }
//   };

//   const handleRefresh = () => {
//     fetchLeaves(0, true);
//   };

//   function countBusinessDays(startDate, endDate) {
//     if (!startDate || !endDate) return 0;

//     const start = new Date(startDate);
//     const end = new Date(endDate);

//     if (start > end) return 0;

//     start.setHours(0, 0, 0, 0);
//     end.setHours(0, 0, 0, 0);

//     const diffTime = end - start;
//     const diffDays = diffTime / (1000 * 60 * 60 * 24);

//     return diffDays + 1;
//   }

//   const filterLeaves = () => {
//     if (selectedFilter === 'ALL') {
//       setFilteredLeaves(leaves);
//     } else {
//       const filtered = leaves.filter(leave => leave.status === selectedFilter);

//       setFilteredLeaves(filtered);
//     }
//   };

//   const getLatestApproval = leave => {
//     if (!leave.approvalDto || leave.approvalDto.length === 0) return null;

//     return leave.approvalDto[leave.approvalDto.length - 1];
//   };

//   const getHODApproval = leave => {
//     if (!leave.approvalDto || leave.approvalDto.length === 0) return null;

//     return leave.approvalDto.find(
//       approval =>
//         approval.resultingStatus === 'HOD_APPROVED' ||
//         approval.resultingStatus === 'HOD_PARTIALLY_APPROVED' ||
//         approval.resultingStatus === 'HOD_REJECTED',
//     );
//   };

//   const getHRApproval = leave => {
//     if (!leave.approvalDto) return null;

//     return leave.approvalDto.find(
//       approval =>
//         approval.resultingStatus === 'APPROVED' ||
//         approval.resultingStatus === 'REJECTED',
//     );
//   };

//   const openActionModal = (leave, type) => {
//     if (!leave) return;

//     setSelectedLeave(leave);
//     setActionType(type);
//     setComment('');

//     const leaveFrom = new Date(leave.fromDate);
//     const leaveTo = new Date(leave.toDate);
//     const requestedDays = leave.requestedDays;

//     const hodApproval = getHODApproval(leave);
//     console.log('hodApproval ', hodApproval);

//     if (userRole === 'HOD') {
//       if (type === 'APPROVE' || type == 'PARTIAL') {
//         setApprovedFromDate(leaveFrom);
//         setApprovedToDate(leaveTo);
//         setShowActionModal(true);
//         return;
//       }

//       if (type === 'REJECT') {
//         setApprovedFromDate(leaveFrom);
//         setApprovedToDate(leaveTo);
//         setApprovedDays(0);
//         setShowActionModal(true);
//         return;
//       }
//     }

//     if (userRole === 'HR') {
//       if (!hodApproval) {
//         Alert.alert(
//           'Action not allowed',
//           'HOD approval is required before HR action.',
//         );
//         return;
//       }

//       const hodFrom = new Date(hodApproval.approvedFrom);
//       const hodTo = new Date(hodApproval.approvedTo);

//       if (type === 'APPROVE' || type === 'REJECT') {
//         setApprovedFromDate(hodFrom);
//         setApprovedToDate(hodTo);

//         if (type === 'REJECT') {
//           setApprovedDays(0);
//         }

//         setShowActionModal(true);
//         return;
//       }

//       if (type === 'PARTIAL') {
//         Alert.alert('Action not allowed', 'HR cannot partially approve leave.');
//         return;
//       }
//     }
//   };

//   const submitAction = async () => {
//     if (!user || !user.id) {
//       Alert.alert('Error', 'User session not found. Please log in again.');
//       return;
//     }

//     if (actionType === 'REJECT') {
//       if (!comment.trim()) {
//         Alert.alert('Error', 'Please provide a reason for rejection');
//         return;
//       }
//     } else if (actionType === 'PARTIAL') {
//       if (!comment.trim()) {
//         Alert.alert('Error', 'Please provide a reason for partial approval');
//         return;
//       }
//       if (approvedDays <= 0 || approvedDays >= selectedLeave.requestedDays) {
//         Alert.alert('Error', 'Approved days must be less than requested days');
//         return;
//       }
//     }

//     const activeRole = roles.includes('HOD') ? 'HOD' : 'HR';

//     const requestBody = {
//       leaveRequestId: selectedLeave.id,
//       approverId: user.id,
//       role: activeRole,
//       approvedFrom: formatDateForApi(approvedFromDate),
//       approvedTo: formatDateForApi(approvedToDate),
//       rejected: actionType === 'REJECT',
//       comment: comment.trim(),
//     };

//     try {
//       setLoading(true);

//       const response = await approveLeave(requestBody);

//       const actionText =
//         actionType === 'REJECT'
//           ? 'rejected'
//           : actionType === 'PARTIAL'
//           ? 'partially approved'
//           : 'approved';

//       Alert.alert('Success', `Leave ${actionText} successfully`);

//       setShowActionModal(false);
//       setComment('');

//       // Refresh from page 0
//       fetchLeaves(0, true);
//     } catch (error) {
//       console.error('Error submitting action:', error);
//       const errorMsg =
//         error.response?.data?.message || 'Failed to process leave request';
//       Alert.alert('Error', errorMsg);
//     } finally {
//       setLoading(false);
//     }
//   };

//   const formatDate = dateString => {
//     const date = new Date(dateString);

//     return date.toLocaleDateString('en-IN', {
//       day: '2-digit',

//       month: 'short',

//       year: 'numeric',
//     });
//   };

//   const formatDateForApi = date => {
//     const year = date.getFullYear();

//     const month = String(date.getMonth() + 1).padStart(2, '0');

//     const day = String(date.getDate()).padStart(2, '0');

//     return `${year}-${month}-${day}`;
//   };

//   const calculateDays = (from, to) => {
//     const diffTime = Math.abs(new Date(to) - new Date(from));

//     const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;

//     return diffDays;
//   };

//   const onFromDateChange = (event, selectedDate) => {
//     setShowFromDatePicker(false);

//     if (selectedDate) {
//       setApprovedFromDate(selectedDate);

//       if (selectedDate > approvedToDate) {
//         setApprovedToDate(selectedDate);
//       }
//     }
//   };

//   const onToDateChange = (event, selectedDate) => {
//     setShowToDatePicker(false);

//     if (selectedDate) {
//       if (selectedDate >= approvedFromDate) {
//         setApprovedToDate(selectedDate);
//       } else {
//         Alert.alert('Error', 'To date must be after from date');
//       }
//     }
//   };

//   const getStatusColor = status => {
//     const colors = {
//       HOD_PENDING: '#FF9800',

//       APPROVED: '#4CAF50',

//       HOD_APPROVED: '#2196F3',

//       HOD_PARTIALLY_APPROVED: '#9C27B0',

//       PARTIALLY_APPROVED: '#9C27B0',

//       REJECTED: '#F44336',

//       HOD_REJECTED: '#F44336',

//       MARKED: '#00BCD4',

//       CANCELLED: '#757575',
//     };

//     return colors[status] || '#999';
//   };

//   const getStatusText = status => {
//     const texts = {
//       HOD_PENDING: 'Pending',

//       APPROVED: 'Approved',

//       HOD_APPROVED: 'HOD Approved',

//       HOD_PARTIALLY_APPROVED: 'Partially Approved',

//       REJECTED: 'Rejected',

//       HOD_REJECTED: 'HOD Rejected',

//       CANCELLED: 'Cancelled',
//     };

//     return texts[status] || status;
//   };

//   const getLeaveTypeText = type => {
//     const texts = {
//       SICK: 'Sick Leave',
//       SL: 'Sick Leave',
//       CASUAL: 'Casual Leave',
//       CL: 'Casual Leave',
//       ANNUAL: 'Annual Leave',
//       EMERGENCY: 'Emergency Leave',
//       LWP: 'Leave Without Pay',
//     };

//     return texts[type] || type;
//   };

//   const getLeaveTypeColor = type => {
//     const colors = {
//       SICK: '#F44336',
//       SL: '#F44336',
//       CASUAL: '#2196F3',
//       CL: '#2196F3',
//       ANNUAL: '#4CAF50',
//       EMERGENCY: '#FF5722',
//       LWP: '#FF9800',
//     };

//     return colors[type] || '#999';
//   };

//   const canTakeAction = leave => {
//     if (userRole === 'HOD') {
//       return leave.status === 'HOD_PENDING';
//     } else if (userRole === 'HR') {
//       return (
//         leave.status === 'HOD_APPROVED' ||
//         leave.status === 'HOD_PARTIALLY_APPROVED'
//       );
//     }

//     return false;
//   };

//   const renderFooter = () => {
//     if (!loadingMore) return null;

//     return (
//       <View style={styles.footerLoader}>
//         <ActivityIndicator size="small" color="#007AFF" />
//         <Text style={styles.footerLoaderText}>Loading more...</Text>
//       </View>
//     );
//   };

//   const renderLeaveCard = ({ item }) => {
//     const latestApproval = getLatestApproval(item);

//     const hodApproval = getHODApproval(item);
//     const hrApproval = getHRApproval(item);

//     return (
//       <View style={styles.card}>
//         <View style={styles.cardHeader}>
//           <View style={styles.employeeInfo}>
//             <View style={styles.avatarPlaceholder}>
//               <Text style={styles.avatarText}>
//                 {item.name

//                   .split(' ')

//                   .map(n => n[0])

//                   .join('')}
//               </Text>
//             </View>

//             <View style={styles.employeeDetails}>
//               <Text style={styles.employeeName}>{item.name}</Text>

//               <Text style={styles.employeeCode}>
//                 {item.employeeCode} • {item.department}
//               </Text>
//             </View>
//           </View>

//           <View
//             style={[
//               styles.statusBadge,

//               { backgroundColor: getStatusColor(item.status) },
//             ]}
//           >
//             <Text style={styles.statusText}>{getStatusText(item.status)}</Text>
//           </View>
//         </View>

//         <View style={styles.cardBody}>
//           <View style={styles.infoRow}>
//             <MaterialIcons name="event-note" size={20} color="#666" />

//             <View style={styles.infoContent}>
//               <Text style={styles.infoLabel}>Leave Type</Text>

//               <View
//                 style={[
//                   styles.leaveTypeBadge,

//                   { backgroundColor: getLeaveTypeColor(item.leaveType) + '20' },
//                 ]}
//               >
//                 <Text
//                   style={[
//                     styles.leaveTypeText,

//                     { color: getLeaveTypeColor(item.leaveType) },
//                   ]}
//                 >
//                   {getLeaveTypeText(item.leaveType)}
//                 </Text>
//               </View>
//             </View>
//           </View>

//           <View style={styles.infoRow}>
//             <MaterialIcons name="date-range" size={20} color="#666" />

//             <View style={styles.infoContent}>
//               <Text style={styles.infoLabel}>Requested Duration</Text>

//               <Text style={styles.infoValue}>
//                 {formatDate(item.fromDate)} - {formatDate(item.toDate)}
//               </Text>

//               <Text style={styles.daysText}>{item.requestedDays} days</Text>
//             </View>
//           </View>

//           {hodApproval && (
//             <View style={styles.approvalInfoBox}>
//               <MaterialIcons name="check-circle" size={16} color="#2196F3" />

//               <View style={styles.approvalInfoContent}>
//                 <Text style={styles.approvalInfoTitle}>HOD Approved</Text>

//                 <Text style={styles.approvalInfoText}>
//                   {formatDate(hodApproval.approvedFrom)} -{' '}
//                   {formatDate(hodApproval.approvedTo)} (
//                   {hodApproval.approvedDays} days)
//                 </Text>

//                 {hodApproval.comment && (
//                   <Text style={styles.approvalComment}>
//                     "{hodApproval.comment}"
//                   </Text>
//                 )}
//               </View>
//             </View>
//           )}

//           {hrApproval && (
//             <View style={styles.approvalInfoBox}>
//               <MaterialIcons name="check-circle" size={16} color="#2196F3" />

//               <View style={styles.approvalInfoContent}>
//                 <Text style={styles.approvalInfoTitle}>HR Approved</Text>

//                 <Text style={styles.approvalInfoText}>
//                   {formatDate(hrApproval.approvedFrom)} -{' '}
//                   {formatDate(hrApproval.approvedTo)} ({hrApproval.approvedDays}{' '}
//                   days)
//                 </Text>

//                 {hrApproval.comment && (
//                   <Text style={styles.approvalComment}>
//                     "{hrApproval.comment}"
//                   </Text>
//                 )}
//               </View>
//             </View>
//           )}

//           <View style={styles.infoRow}>
//             <MaterialIcons name="description" size={20} color="#666" />

//             <View style={styles.infoContent}>
//               <Text style={styles.infoLabel}>Reason</Text>

//               <Text style={styles.infoValue}>{item.reason}</Text>
//             </View>
//           </View>

//           <View style={styles.infoRow}>
//             <MaterialIcons name="access-time" size={20} color="#666" />

//             <View style={styles.infoContent}>
//               <Text style={styles.infoLabel}>Applied On</Text>

//               <Text style={styles.infoValue}>
//                 {formatDate(item.requestedAt)}
//               </Text>
//             </View>
//           </View>
//         </View>

//         {canTakeAction(item) && (
//           <View style={styles.cardActions}>
//             <TouchableOpacity
//               style={styles.rejectButton}
//               onPress={() => openActionModal(item, 'REJECT')}
//             >
//               <MaterialIcons name="close" size={20} color="#F44336" />

//               <Text style={styles.rejectButtonText}>Reject</Text>
//             </TouchableOpacity>

//             {userRole === 'HOD' && (
//               <TouchableOpacity
//                 style={styles.partialButton}
//                 onPress={() => openActionModal(item, 'PARTIAL')}
//               >
//                 <MaterialIcons name="schedule" size={20} color="#9C27B0" />

//                 <Text style={styles.partialButtonText}>Partial</Text>
//               </TouchableOpacity>
//             )}

//             <TouchableOpacity
//               style={styles.approveButton}
//               onPress={() => openActionModal(item, 'APPROVE')}
//             >
//               <MaterialIcons name="check" size={20} color="#fff" />

//               <Text style={styles.approveButtonText}>Approve</Text>
//             </TouchableOpacity>
//           </View>
//         )}
//       </View>
//     );
//   };

//   if (loading && leaves.length === 0) {
//     return (
//       <View style={styles.loadingContainer}>
//         <ActivityIndicator size="large" color="#007AFF" />
//       </View>
//     );
//   }

// import React, { useState, useEffect } from 'react';
// import {
//   View,
//   Text,
//   StyleSheet,
//   ScrollView,
//   TouchableOpacity,
//   FlatList,
//   ActivityIndicator,
//   Modal,
//   TextInput,
//   Alert,
// } from 'react-native';

// import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
// import DateTimePicker from '@react-native-community/datetimepicker';
// import { SafeAreaView } from 'react-native-safe-area-context';
// import { useAuth } from '../auth/AuthContext';

// import {
//   getPendingLeavesForHr,
//   approveLeave,
//   getPendingLeavesForHod,
// } from '../api/api';

// const LeaveApprovalScreen = ({ navigation }) => {
//   const { roles, user } = useAuth();

//   const [userRole, setUserRole] = useState(null);

//   const [leaves, setLeaves] = useState([]);
//   const [filteredLeaves, setFilteredLeaves] = useState([]);
//   const [loading, setLoading] = useState(true);
//   const [loadingMore, setLoadingMore] = useState(false);
//   const [refreshing, setRefreshing] = useState(false);

//   const [selectedFilter, setSelectedFilter] = useState('ALL');

//   // Pagination
//   const [currentPage, setCurrentPage] = useState(0);
//   const [totalPages, setTotalPages] = useState(0);
//   const [hasMore, setHasMore] = useState(true);
//   const pageSize = 10;

//   // Modal / approval
//   const [showActionModal, setShowActionModal] = useState(false);
//   const [selectedLeave, setSelectedLeave] = useState(null);
//   const [actionType, setActionType] = useState('APPROVE');
//   const [approvedFromDate, setApprovedFromDate] = useState(new Date());
//   const [approvedToDate, setApprovedToDate] = useState(new Date());
//   const [showFromDatePicker, setShowFromDatePicker] = useState(false);
//   const [showToDatePicker, setShowToDatePicker] = useState(false);
//   const [comment, setComment] = useState('');
//   const [approvedDays, setApprovedDays] = useState(0);

//   /* ---------------- ROLE RESOLUTION (ONCE) ---------------- */
//   useEffect(() => {
//     if (!roles || roles.length === 0) return;

//     const resolvedRole = roles.includes('HOD') ? 'HOD' : 'HR';
//     setUserRole(resolvedRole);
//   }, [roles]);

//   /* ---------------- INITIAL FETCH ---------------- */
//   useEffect(() => {
//     if (!userRole) return;
//     fetchLeaves(0, true);
//   }, [userRole]);

//   /* ---------------- FILTER ---------------- */
//   useEffect(() => {
//     if (selectedFilter === 'ALL') {
//       setFilteredLeaves(leaves);
//     } else {
//       setFilteredLeaves(leaves.filter(l => l.status === selectedFilter));
//     }
//   }, [selectedFilter, leaves]);

//   /* ---------------- FETCH LEAVES ---------------- */
//   const fetchLeaves = async (page = 0, isRefresh = false) => {
//     try {
//       if (isRefresh) {
//         setRefreshing(true);
//         setCurrentPage(0);
//         setLeaves([]);
//       } else if (page === 0) {
//         setLoading(true);
//       } else {
//         setLoadingMore(true);
//       }

//       const data =
//         userRole === 'HOD'
//           ? await getPendingLeavesForHod(page, pageSize)
//           : await getPendingLeavesForHr(page, pageSize);

//       const enriched = data.content.map(l => ({
//         ...l,
//         employeeCode: `EMP${String(l.employeeId).padStart(3, '0')}`,
//         department: l.department || 'IT',
//       }));

//       if (isRefresh || page === 0) {
//         setLeaves(enriched);
//       } else {
//         setLeaves(prev => [...prev, ...enriched]);
//       }

//       setCurrentPage(data.number);
//       setTotalPages(data.totalPages);
//       setHasMore(!data.last);
//     } catch (e) {
//       console.error(e);
//       Alert.alert('Error', 'Failed to load leave requests');
//     } finally {
//       setLoading(false);
//       setLoadingMore(false);
//       setRefreshing(false);
//     }
//   };

//   const handleLoadMore = () => {
//     if (!loadingMore && hasMore && !refreshing) {
//       fetchLeaves(currentPage + 1);
//     }
//   };

//   const handleRefresh = () => {
//     fetchLeaves(0, true);
//   };

//   /* ---------------- APPROVAL HELPERS ---------------- */
//   const getHODApproval = leave =>
//     leave.approvalDto?.find(a =>
//       ['HOD_APPROVED', 'HOD_PARTIALLY_APPROVED', 'HOD_REJECTED'].includes(
//         a.resultingStatus,
//       ),
//     );

//   const submitAction = async () => {
//     if (!user?.id) {
//       Alert.alert('Error', 'Session expired');
//       return;
//     }

//     if (!comment.trim() && actionType !== 'APPROVE') {
//       Alert.alert('Error', 'Comment required');
//       return;
//     }

//     const payload = {
//       leaveRequestId: selectedLeave.id,
//       approverId: user.id,
//       role: userRole,
//       approvedFrom: formatDateForApi(approvedFromDate),
//       approvedTo: formatDateForApi(approvedToDate),
//       rejected: actionType === 'REJECT',
//       comment: comment.trim(),
//     };

//     try {
//       setLoading(true);
//       await approveLeave(payload);
//       Alert.alert('Success', 'Action completed');
//       setShowActionModal(false);
//       setComment('');
//       fetchLeaves(0, true);
//     } catch (e) {
//       Alert.alert('Error', 'Action failed');
//     } finally {
//       setLoading(false);
//     }
//   };

//   /* ---------------- UTILS ---------------- */
//   const formatDateForApi = d =>
//     `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(
//       d.getDate(),
//     ).padStart(2, '0')}`;

//   /* ---------------- RENDER ---------------- */
//   if (loading && leaves.length === 0) {
//     return (
//       <View style={styles.loadingContainer}>
//         <ActivityIndicator size="large" />
//       </View>
//     );
//   }

// import React, { useState, useEffect, useMemo } from 'react';
// import {
//   View,
//   Text,
//   StyleSheet,
//   ScrollView,
//   TouchableOpacity,
//   FlatList,
//   ActivityIndicator,
//   Modal,
//   TextInput,
//   Alert,
// } from 'react-native';

// import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
// import DateTimePicker from '@react-native-community/datetimepicker';
// import { SafeAreaView } from 'react-native-safe-area-context';
// import { useAuth } from '../auth/AuthContext';

// import {
//   getPendingLeavesForHr,
//   approveLeave,
//   getPendingLeavesForHod,
// } from '../api/api';

// const LeaveApprovalScreen = ({ navigation }) => {
//   const { roles, user } = useAuth();

//   // Component States
//   const [userRole, setUserRole] = useState(null);
//   const [leaves, setLeaves] = useState([]);
//   const [filteredLeaves, setFilteredLeaves] = useState([]);
//   const [loading, setLoading] = useState(true);
//   const [loadingMore, setLoadingMore] = useState(false);
//   const [refreshing, setRefreshing] = useState(false);
//   const [selectedFilter, setSelectedFilter] = useState('ALL');

//   // Pagination
//   const [currentPage, setCurrentPage] = useState(0);
//   const [totalPages, setTotalPages] = useState(0);
//   const [hasMore, setHasMore] = useState(true);
//   const pageSize = 10;

//   // Modal / Approval States
//   const [showActionModal, setShowActionModal] = useState(false);
//   const [selectedLeave, setSelectedLeave] = useState(null);
//   const [actionType, setActionType] = useState('APPROVE');
//   const [approvedFromDate, setApprovedFromDate] = useState(new Date());
//   const [approvedToDate, setApprovedToDate] = useState(new Date());
//   const [showFromDatePicker, setShowFromDatePicker] = useState(false);
//   const [showToDatePicker, setShowToDatePicker] = useState(false);
//   const [comment, setComment] = useState('');

//   /* ---------------- ROLE & INITIAL FETCH ---------------- */
//   useEffect(() => {
//     if (!roles || roles.length === 0) return;

//     // Determine role immediately to avoid state lag
//     const resolvedRole = roles.includes('HOD') ? 'HOD' : 'HR';
//     setUserRole(resolvedRole);

//     // Fetch immediately using the resolved variable
//     fetchLeaves(0, true, resolvedRole);
//   }, [roles]);

//   /* ---------------- FETCH LEAVES ---------------- */
//   // Added 'roleOverride' to ensure we never call the wrong API during state updates
//   const fetchLeaves = async (page = 0, isRefresh = false, roleOverride = null) => {
//     const activeRole = roleOverride || userRole;

//     // If we still don't have a role, we can't fetch
//     if (!activeRole) return;

//     try {
//       if (isRefresh) {
//         setRefreshing(true);
//         setCurrentPage(0);
//       } else if (page === 0) {
//         setLoading(true);
//       } else {
//         setLoadingMore(true);
//       }

//       // Logic switch based on explicit role
//       const data = activeRole === 'HOD'
//         ? await getPendingLeavesForHod(page, pageSize)
//         : await getPendingLeavesForHr(page, pageSize);

//       const enriched = data.content.map(l => ({
//         ...l,
//         employeeCode: `EMP${String(l.employeeId).padStart(3, '0')}`,
//         department: l.department || 'IT',
//       }));

//       if (isRefresh || page === 0) {
//         setLeaves(enriched);
//       } else {
//         setLeaves(prev => [...prev, ...enriched]);
//       }

//       setCurrentPage(data.number);
//       setTotalPages(data.totalPages);
//       setHasMore(!data.last);
//     } catch (e) {
//       console.error("Fetch error:", e);
//       Alert.alert('Error', 'Failed to load leave requests');
//     } finally {
//       setLoading(false);
//       setLoadingMore(false);
//       setRefreshing(false);
//     }
//   };

//   /* ---------------- ACTIONS ---------------- */
//   const handleRefresh = () => {
//     fetchLeaves(0, true, userRole);
//   };

//   const handleLoadMore = () => {
//     if (!loadingMore && hasMore && !refreshing) {
//       fetchLeaves(currentPage + 1, false, userRole);
//     }
//   };

//   const submitAction = async () => {
//     if (!user?.id || !userRole) {
//       Alert.alert('Error', 'Session or Role missing. Please login again.');
//       return;
//     }

//     if (!comment.trim() && actionType !== 'APPROVE') {
//       Alert.alert('Error', 'Comment required for rejection or partial approval');
//       return;
//     }

//     const payload = {
//       leaveRequestId: selectedLeave.id,
//       approverId: user.id,
//       role: userRole, // Send 'HOD' or 'HR' explicitly
//       approvedFrom: formatDateForApi(approvedFromDate),
//       approvedTo: formatDateForApi(approvedToDate),
//       rejected: actionType === 'REJECT',
//       comment: comment.trim() || 'Approved',
//     };

//     try {
//       setLoading(true);
//       await approveLeave(payload);
//       Alert.alert('Success', 'Action completed successfully');
//       setShowActionModal(false);
//       setComment('');

//       // Refresh with the current role
//       fetchLeaves(0, true, userRole);
//     } catch (e) {
//       console.error("Submit error:", e);
//       Alert.alert('Error', e.response?.data?.message || 'Action failed');
//     } finally {
//       setLoading(false);
//     }
//   };

//   /* ---------------- FILTER LOGIC ---------------- */
//   useEffect(() => {
//     if (selectedFilter === 'ALL') {
//       setFilteredLeaves(leaves);
//     } else {
//       setFilteredLeaves(leaves.filter(l => l.status === selectedFilter));
//     }
//   }, [selectedFilter, leaves]);

//   /* ---------------- HELPERS ---------------- */
//   const getHODApproval = leave =>
//     leave.approvalDto?.find(a =>
//       ['HOD_APPROVED', 'HOD_PARTIALLY_APPROVED', 'HOD_REJECTED'].includes(a.resultingStatus)
//     );

//   const formatDateForApi = d =>
//     `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

//   const canTakeAction = leave => {
//     if (userRole === 'HOD') return leave.status === 'HOD_PENDING';
//     if (userRole === 'HR') return ['HOD_APPROVED', 'HOD_PARTIALLY_APPROVED'].includes(leave.status);
//     return false;
//   };

//   /* ---------------- RENDER ---------------- */
//   if (loading && leaves.length === 0) {
//     return (
//       <View style={styles.loadingContainer}>
//         <ActivityIndicator size="large" color="#007AFF" />
//       </View>
//     );
//   }

// import React, { useState, useEffect, useMemo } from 'react';
// import {
//   View,
//   Text,
//   StyleSheet,
//   ScrollView,
//   TouchableOpacity,
//   FlatList,
//   ActivityIndicator,
//   Modal,
//   TextInput,
//   Alert,
// } from 'react-native';

// import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
// import DateTimePicker from '@react-native-community/datetimepicker';
// import { SafeAreaView } from 'react-native-safe-area-context';
// import { useAuth } from '../auth/AuthContext';

// import {
//   getPendingLeavesForHr,
//   approveLeave,
//   getPendingLeavesForHod,
// } from '../api/api';

// const LeaveApprovalScreen = ({ navigation }) => {
//   const { roles, user } = useAuth();

//   // Component States
//   const [userRole, setUserRole] = useState(null);
//   const [leaves, setLeaves] = useState([]);
//   const [filteredLeaves, setFilteredLeaves] = useState([]);
//   const [loading, setLoading] = useState(true);
//   const [loadingMore, setLoadingMore] = useState(false);
//   const [refreshing, setRefreshing] = useState(false);
//   const [selectedFilter, setSelectedFilter] = useState('ALL');

//   // Pagination
//   const [currentPage, setCurrentPage] = useState(0);
//   const [totalPages, setTotalPages] = useState(0);
//   const [hasMore, setHasMore] = useState(true);
//   const pageSize = 10;

//   // Modal / Approval States
//   const [showActionModal, setShowActionModal] = useState(false);
//   const [selectedLeave, setSelectedLeave] = useState(null);
//   const [actionType, setActionType] = useState('APPROVE');
//   const [approvedFromDate, setApprovedFromDate] = useState(new Date());
//   const [approvedToDate, setApprovedToDate] = useState(new Date());
//   const [showFromDatePicker, setShowFromDatePicker] = useState(false);
//   const [showToDatePicker, setShowToDatePicker] = useState(false);
//   const [comment, setComment] = useState('');

//   /* ---------------- ROLE & INITIAL FETCH ---------------- */
//   useEffect(() => {
//     if (!roles || roles.length === 0) return;

//     // Determine role immediately to avoid state lag
//     const resolvedRole = roles.includes('HOD') ? 'HOD' : 'HR';
//     setUserRole(resolvedRole);

//     // Fetch immediately using the resolved variable
//     fetchLeaves(0, true, resolvedRole);
//   }, [roles]);

//   /* ---------------- FETCH LEAVES ---------------- */
//   // Added 'roleOverride' to ensure we never call the wrong API during state updates
//   const fetchLeaves = async (
//     page = 0,
//     isRefresh = false,
//     roleOverride = null,
//   ) => {
//     const activeRole = roleOverride || userRole;

//     // If we still don't have a role, we can't fetch
//     if (!activeRole) return;

//     try {
//       if (isRefresh) {
//         setRefreshing(true);
//         setCurrentPage(0);
//       } else if (page === 0) {
//         setLoading(true);
//       } else {
//         setLoadingMore(true);
//       }

//       // Logic switch based on explicit role
//       const data =
//         activeRole === 'HOD'
//           ? await getPendingLeavesForHod(page, pageSize)
//           : await getPendingLeavesForHr(page, pageSize);

//       const enriched = data.content.map(l => ({
//         ...l,
//         employeeCode: `EMP${String(l.employeeId).padStart(3, '0')}`,
//         department: l.department || 'IT',
//       }));

//       if (isRefresh || page === 0) {
//         setLeaves(enriched);
//       } else {
//         setLeaves(prev => [...prev, ...enriched]);
//       }

//       setCurrentPage(data.number);
//       setTotalPages(data.totalPages);
//       setHasMore(!data.last);
//     } catch (e) {
//       console.error('Fetch error:', e);
//       Alert.alert('Error', 'Failed to load leave requests');
//     } finally {
//       setLoading(false);
//       setLoadingMore(false);
//       setRefreshing(false);
//     }
//   };

//   /* ---------------- ACTIONS ---------------- */
//   const handleRefresh = () => {
//     fetchLeaves(0, true, userRole);
//   };

//   const handleLoadMore = () => {
//     if (!loadingMore && hasMore && !refreshing) {
//       fetchLeaves(currentPage + 1, false, userRole);
//     }
//   };

//   const submitAction = async () => {
//     if (!user?.id || !userRole) {
//       Alert.alert('Error', 'Session or Role missing. Please login again.');
//       return;
//     }

//     if (!comment.trim() && actionType !== 'APPROVE') {
//       Alert.alert(
//         'Error',
//         'Comment required for rejection or partial approval',
//       );
//       return;
//     }

//     const payload = {
//       leaveRequestId: selectedLeave.id,
//       approverId: user.id,
//       role: userRole, // Send 'HOD' or 'HR' explicitly
//       approvedFrom: formatDateForApi(approvedFromDate),
//       approvedTo: formatDateForApi(approvedToDate),
//       rejected: actionType === 'REJECT',
//       comment: comment.trim() || 'Approved',
//     };

//     try {
//       setLoading(true);
//       await approveLeave(payload);
//       Alert.alert('Success', 'Action completed successfully');
//       setShowActionModal(false);
//       setComment('');

//       // Refresh with the current role
//       fetchLeaves(0, true, userRole);
//     } catch (e) {
//       console.error('Submit error:', e);
//       Alert.alert('Error', e.response?.data?.message || 'Action failed');
//     } finally {
//       setLoading(false);
//     }
//   };

//   /* ---------------- FILTER LOGIC ---------------- */
//   useEffect(() => {
//     if (selectedFilter === 'ALL') {
//       setFilteredLeaves(leaves);
//     } else {
//       setFilteredLeaves(leaves.filter(l => l.status === selectedFilter));
//     }
//   }, [selectedFilter, leaves]);

//   /* ---------------- HELPERS ---------------- */
//   const getHODApproval = leave =>
//     leave.approvalDto?.find(a =>
//       ['HOD_APPROVED', 'HOD_PARTIALLY_APPROVED', 'HOD_REJECTED'].includes(
//         a.resultingStatus,
//       ),
//     );

//   const formatDateForApi = d =>
//     `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(
//       d.getDate(),
//     ).padStart(2, '0')}`;

//   const canTakeAction = leave => {
//     if (userRole === 'HOD') return leave.status === 'HOD_PENDING';
//     if (userRole === 'HR')
//       return ['HOD_APPROVED', 'HOD_PARTIALLY_APPROVED'].includes(leave.status);
//     return false;
//   };

//   /* ---------------- RENDER ---------------- */
//   if (loading && leaves.length === 0) {
//     return (
//       <View style={styles.loadingContainer}>
//         <ActivityIndicator size="large" color="#007AFF" />
//       </View>
//     );
//   }

import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  FlatList,
  ActivityIndicator,
  Modal,
  TextInput,
  Alert,
} from 'react-native';

import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import DateTimePicker from '@react-native-community/datetimepicker';
import { useAuth } from '../auth/AuthContext';
import { SafeAreaView } from 'react-native-safe-area-context';

// Import your API functions
import {
  getPendingLeavesForHr,
  approveLeave,
  getPendingLeavesForHod,
} from '../api/api';

const LeaveApprovalScreen = ({ navigation }) => {
  const { roles, user } = useAuth();

  const [leaves, setLeaves] = useState([]);
  const [filteredLeaves, setFilteredLeaves] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadingMore, setLoadingMore] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const [selectedFilter, setSelectedFilter] = useState('ALL');
  const [userRole, setUserRole] = useState(null);

  // Pagination states
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const pageSize = 10;

  // Modal states
  const [showActionModal, setShowActionModal] = useState(false);
  const [selectedLeave, setSelectedLeave] = useState(null);
  const [actionType, setActionType] = useState('APPROVE');

  // Approval states
  const [approvedFromDate, setApprovedFromDate] = useState(new Date());
  const [approvedToDate, setApprovedToDate] = useState(new Date());
  const [showFromDatePicker, setShowFromDatePicker] = useState(false);
  const [showToDatePicker, setShowToDatePicker] = useState(false);
  const [comment, setComment] = useState('Approved!!!');
  const [approvedDays, setApprovedDays] = useState(0);

  /* ---------------- FIX 1: ROLE INITIALIZATION ---------------- */
  useEffect(() => {
    if (!roles || roles.length === 0) return;

    // Resolve role immediately
    const currentActiveRole = roles.includes('HOD') ? 'HOD' : 'HR';
    setUserRole(currentActiveRole);

    // Pass the resolved role directly to fetch function to prevent 403 Forbidden
    fetchLeaves(0, true, currentActiveRole);
  }, [roles]);

  useEffect(() => {
    filterLeaves();
  }, [selectedFilter, leaves]);

  useEffect(() => {
    if (approvedFromDate && approvedToDate) {
      const days = countBusinessDays(approvedFromDate, approvedToDate);
      setApprovedDays(days);
    }
  }, [approvedFromDate, approvedToDate]);

  /* ---------------- FIX 2: FILTERS DEFINITION ---------------- */
  // Moved this inside the component body so it's always accessible to the UI
  const filters =
    userRole === 'HOD'
      ? ['ALL', 'HOD_PENDING', 'HOD_APPROVED']
      : ['ALL', 'HOD_APPROVED', 'HOD_PARTIALLY_APPROVED', 'APPROVED'];

  const STATUS_PRIORITY = {
    HOD_APPROVED: 1,
    HOD_PARTIALLY_APPROVED: 2,
    HOD_PENDING: 3,
    APPROVED: 4,
    REJECTED: 5,
    HOD_REJECTED: 5,
  };

  /* ---------------- FIX 3: FETCH LOGIC ---------------- */
  const fetchLeaves = async (
    page = 0,
    isRefresh = false,
    activeRole = null,
  ) => {
    // Priority: 1. Argument passed 2. State variable 3. Recalculate from Auth
    const roleToUse =
      activeRole || userRole || (roles.includes('HOD') ? 'HOD' : 'HR');

    try {
      if (isRefresh) {
        setRefreshing(true);
        setCurrentPage(0);
      } else if (page === 0) {
        setLoading(true);
      } else {
        setLoadingMore(true);
      }

      const data =
        roleToUse === 'HOD'
          ? await getPendingLeavesForHod(page, pageSize)
          : await getPendingLeavesForHr(page, pageSize);

      console.log('Leave Requests Response: ', data);

      const enrichedData = data.content.map(leave => ({
        ...leave,
        employeeCode: `EMP${String(leave.employeeId).padStart(3, '0')}`,
        department: leave.department || 'IT',
      }));

      const sortedLeaves = enrichedData.sort((a, b) => {
        const statusDiff =
          (STATUS_PRIORITY[a.status] || 99) - (STATUS_PRIORITY[b.status] || 99);
        if (statusDiff !== 0) return statusDiff;
        return new Date(b.requestedAt) - new Date(a.requestedAt);
      });

      if (isRefresh || page === 0) {
        setLeaves(sortedLeaves);
      } else {
        setLeaves(prevLeaves => [...prevLeaves, ...sortedLeaves]);
      }

      setTotalPages(data.totalPages);
      setCurrentPage(data.number);
      setHasMore(!data.last);
    } catch (error) {
      console.error('Error fetching leaves:', error);
      Alert.alert('Error', 'Failed to load leave requests');
    } finally {
      setLoading(false);
      setLoadingMore(false);
      setRefreshing(false);
    }
  };

  const handleLoadMore = () => {
    if (!loadingMore && hasMore && !refreshing) {
      fetchLeaves(currentPage + 1, false, userRole);
    }
  };

  const handleRefresh = () => {
    fetchLeaves(0, true, userRole);
  };

  function countBusinessDays(startDate, endDate) {
    if (!startDate || !endDate) return 0;
    const start = new Date(startDate);
    const end = new Date(endDate);
    if (start > end) return 0;
    start.setHours(0, 0, 0, 0);
    end.setHours(0, 0, 0, 0);
    const diffTime = end - start;
    const diffDays = diffTime / (1000 * 60 * 60 * 24);
    return diffDays + 1;
  }

  const filterLeaves = () => {
    if (selectedFilter === 'ALL') {
      setFilteredLeaves(leaves);
    } else {
      const filtered = leaves.filter(leave => leave.status === selectedFilter);
      setFilteredLeaves(filtered);
    }
  };

  const getLatestApproval = leave => {
    if (!leave.approvalDto || leave.approvalDto.length === 0) return null;
    return leave.approvalDto[leave.approvalDto.length - 1];
  };

  const getHODApproval = leave => {
    if (!leave.approvalDto || leave.approvalDto.length === 0) return null;
    return leave.approvalDto.find(
      approval =>
        approval.resultingStatus === 'HOD_APPROVED' ||
        approval.resultingStatus === 'HOD_PARTIALLY_APPROVED' ||
        approval.resultingStatus === 'HOD_REJECTED',
    );
  };

  const getHRApproval = leave => {
    if (!leave.approvalDto) return null;
    return leave.approvalDto.find(
      approval =>
        approval.resultingStatus === 'APPROVED' ||
        approval.resultingStatus === 'REJECTED',
    );
  };

  const openActionModal = (leave, type) => {
    if (!leave) return;

    setSelectedLeave(leave);
    setActionType(type);
    setComment('');

    const leaveFrom = new Date(leave.fromDate);
    const leaveTo = new Date(leave.toDate);

    const hodApproval = getHODApproval(leave);

    if (userRole === 'HOD') {
      if (type === 'APPROVE' || type == 'PARTIAL') {
        setApprovedFromDate(leaveFrom);
        setApprovedToDate(leaveTo);
        setShowActionModal(true);
        return;
      }
      if (type === 'REJECT') {
        setApprovedFromDate(leaveFrom);
        setApprovedToDate(leaveTo);
        setApprovedDays(0);
        setShowActionModal(true);
        return;
      }
    }

    if (userRole === 'HR') {
      if (!hodApproval) {
        Alert.alert(
          'Action not allowed',
          'HOD approval is required before HR action.',
        );
        return;
      }
      const hodFrom = new Date(hodApproval.approvedFrom);
      const hodTo = new Date(hodApproval.approvedTo);
      if (type === 'APPROVE' || type === 'REJECT') {
        setApprovedFromDate(hodFrom);
        setApprovedToDate(hodTo);
        if (type === 'REJECT') setApprovedDays(0);
        setShowActionModal(true);
        return;
      }
      if (type === 'PARTIAL') {
        Alert.alert('Action not allowed', 'HR cannot partially approve leave.');
        return;
      }
    }
  };

  const submitAction = async () => {
    if (!user || !user.id) {
      Alert.alert('Error', 'User session not found. Please log in again.');
      return;
    }

    if (actionType === 'REJECT' && !comment.trim()) {
      Alert.alert('Error', 'Please provide a reason for rejection');
      return;
    } else if (actionType === 'PARTIAL') {
      if (!comment.trim()) {
        Alert.alert('Error', 'Please provide a reason for partial approval');
        return;
      }
      if (approvedDays <= 0 || approvedDays >= selectedLeave.requestedDays) {
        Alert.alert('Error', 'Approved days must be less than requested days');
        return;
      }
    }

    const requestBody = {
      leaveRequestId: selectedLeave.id,
      approverId: user.id,
      role: userRole, // Uses the state we resolved
      approvedFrom: formatDateForApi(approvedFromDate),
      approvedTo: formatDateForApi(approvedToDate),
      rejected: actionType === 'REJECT',
      comment: comment.trim() || 'Approved',
    };

    try {
      setLoading(true);
      await approveLeave(requestBody);
      Alert.alert('Success', `Leave processed successfully`);
      setShowActionModal(false);
      setComment('');
      fetchLeaves(0, true, userRole);
    } catch (error) {
      console.error('Error submitting action:', error);
      const errorMsg =
        error.response?.data?.message || 'Failed to process leave request';
      Alert.alert('Error', errorMsg);
    } finally {
      setLoading(false);
    }
  };

  const formatDate = dateString => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    });
  };

  const formatDateForApi = date => {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  };

  const onFromDateChange = (event, selectedDate) => {
    setShowFromDatePicker(false);
    if (selectedDate) {
      setApprovedFromDate(selectedDate);
      if (selectedDate > approvedToDate) setApprovedToDate(selectedDate);
    }
  };

  const onToDateChange = (event, selectedDate) => {
    setShowToDatePicker(false);
    if (selectedDate) {
      if (selectedDate >= approvedFromDate) {
        setApprovedToDate(selectedDate);
      } else {
        Alert.alert('Error', 'To date must be after from date');
      }
    }
  };

  const getStatusColor = status => {
    const colors = {
      HOD_PENDING: '#FF9800',
      APPROVED: '#4CAF50',
      HOD_APPROVED: '#2196F3',
      HOD_PARTIALLY_APPROVED: '#9C27B0',
      PARTIALLY_APPROVED: '#9C27B0',
      REJECTED: '#F44336',
      HOD_REJECTED: '#F44336',
      MARKED: '#00BCD4',
      CANCELLED: '#757575',
    };
    return colors[status] || '#999';
  };

  const getStatusText = status => {
    const texts = {
      HOD_PENDING: 'Pending',
      APPROVED: 'Approved',
      HOD_APPROVED: 'HOD Approved',
      HOD_PARTIALLY_APPROVED: 'Partially Approved',
      REJECTED: 'Rejected',
      HOD_REJECTED: 'HOD Rejected',
      CANCELLED: 'Cancelled',
    };
    return texts[status] || status;
  };

  const getLeaveTypeText = type => {
    const texts = {
      SICK: 'Sick Leave',
      SL: 'Sick Leave',
      CASUAL: 'Casual Leave',
      CL: 'Casual Leave',
      ANNUAL: 'Annual Leave',
      EMERGENCY: 'Emergency Leave',
      LWP: 'Leave Without Pay',
    };
    return texts[type] || type;
  };

  const getLeaveTypeColor = type => {
    const colors = {
      SICK: '#F44336',
      SL: '#F44336',
      CASUAL: '#2196F3',
      CL: '#2196F3',
      ANNUAL: '#4CAF50',
      EMERGENCY: '#FF5722',
      LWP: '#FF9800',
    };
    return colors[type] || '#999';
  };

  const canTakeAction = leave => {
    if (userRole === 'HOD') return leave.status === 'HOD_PENDING';
    if (userRole === 'HR')
      return (
        leave.status === 'HOD_APPROVED' ||
        leave.status === 'HOD_PARTIALLY_APPROVED'
      );
    return false;
  };

  const renderFooter = () => {
    if (!loadingMore) return null;
    return (
      <View style={styles.footerLoader}>
        <ActivityIndicator size="small" color="#007AFF" />
        <Text style={styles.footerLoaderText}>Loading more...</Text>
      </View>
    );
  };

  const renderLeaveCard = ({ item }) => {
    const hodApproval = getHODApproval(item);
    const hrApproval = getHRApproval(item);

    return (
      <View style={styles.card}>
        <View style={styles.cardHeader}>
          <View style={styles.employeeInfo}>
            <View style={styles.avatarPlaceholder}>
              <Text style={styles.avatarText}>
                {item.name
                  .split(' ')
                  .map(n => n[0])
                  .join('')}
              </Text>
            </View>
            <View style={styles.employeeDetails}>
              <Text style={styles.employeeName}>{item.name}</Text>
              <Text style={styles.employeeCode}>
                {item.employeeCode} • {item.department}
              </Text>
            </View>
          </View>
          <View
            style={[
              styles.statusBadge,
              { backgroundColor: getStatusColor(item.status) },
            ]}
          >
            <Text style={styles.statusText}>{getStatusText(item.status)}</Text>
          </View>
        </View>

        <View style={styles.cardBody}>
          <View style={styles.infoRow}>
            <MaterialIcons name="event-note" size={20} color="#666" />
            <View style={styles.infoContent}>
              <Text style={styles.infoLabel}>Leave Type</Text>
              <View
                style={[
                  styles.leaveTypeBadge,
                  { backgroundColor: getLeaveTypeColor(item.leaveType) + '20' },
                ]}
              >
                <Text
                  style={[
                    styles.leaveTypeText,
                    { color: getLeaveTypeColor(item.leaveType) },
                  ]}
                >
                  {getLeaveTypeText(item.leaveType)}
                </Text>
              </View>
            </View>
          </View>

          <View style={styles.infoRow}>
            <MaterialIcons name="date-range" size={20} color="#666" />
            <View className="" style={styles.infoContent}>
              <Text style={styles.infoLabel}>Requested Duration</Text>
              <Text style={styles.infoValue}>
                {formatDate(item.fromDate)} - {formatDate(item.toDate)}
              </Text>
              <Text style={styles.daysText}>{item.requestedDays} days</Text>
            </View>
          </View>

          {hodApproval && (
            <View style={styles.approvalInfoBox}>
              <MaterialIcons name="check-circle" size={16} color="#2196F3" />
              <View style={styles.approvalInfoContent}>
                <Text style={styles.approvalInfoTitle}>HOD Approved</Text>
                <Text style={styles.approvalInfoText}>
                  {formatDate(hodApproval.approvedFrom)} -{' '}
                  {formatDate(hodApproval.approvedTo)} (
                  {hodApproval.approvedDays} days)
                </Text>
                {hodApproval.comment && (
                  <Text style={styles.approvalComment}>
                    "{hodApproval.comment}"
                  </Text>
                )}
              </View>
            </View>
          )}

          {hrApproval && (
            <View style={styles.approvalInfoBox}>
              <MaterialIcons name="check-circle" size={16} color="#2196F3" />
              <View style={styles.approvalInfoContent}>
                <Text style={styles.approvalInfoTitle}>HR Approved</Text>
                <Text style={styles.approvalInfoText}>
                  {formatDate(hrApproval.approvedFrom)} -{' '}
                  {formatDate(hrApproval.approvedTo)} ({hrApproval.approvedDays}{' '}
                  days)
                </Text>
                {hrApproval.comment && (
                  <Text style={styles.approvalComment}>
                    "{hrApproval.comment}"
                  </Text>
                )}
              </View>
            </View>
          )}

          <View style={styles.infoRow}>
            <MaterialIcons name="description" size={20} color="#666" />
            <View style={styles.infoContent}>
              <Text style={styles.infoLabel}>Reason</Text>
              <Text style={styles.infoValue}>{item.reason}</Text>
            </View>
          </View>
        </View>

        {canTakeAction(item) && (
          <View style={styles.cardActions}>
            <TouchableOpacity
              style={styles.rejectButton}
              onPress={() => openActionModal(item, 'REJECT')}
            >
              <MaterialIcons name="close" size={20} color="#F44336" />
              <Text style={styles.rejectButtonText}>Reject</Text>
            </TouchableOpacity>
            {userRole === 'HOD' && (
              <TouchableOpacity
                style={styles.partialButton}
                onPress={() => openActionModal(item, 'PARTIAL')}
              >
                <MaterialIcons name="schedule" size={20} color="#9C27B0" />
                <Text style={styles.partialButtonText}>Partial</Text>
              </TouchableOpacity>
            )}
            <TouchableOpacity
              style={styles.approveButton}
              onPress={() => openActionModal(item, 'APPROVE')}
            >
              <MaterialIcons name="check" size={20} color="#fff" />
              <Text style={styles.approveButtonText}>Approve</Text>
            </TouchableOpacity>
          </View>
        )}
      </View>
    );
  };

  if (loading && leaves.length === 0) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#007AFF" />
      </View>
    );
  }

  return (
    <SafeAreaView style={{ flex: 1 }} edges={['top']}>
      <View style={styles.container}>
        {/* <View style={styles.header}>
          <Text style={styles.headerTitle}>
            {userRole === 'HOD' ? 'HOD' : 'HR'} Approvals
          </Text>

          <View style={{ width: 24 }} />
        </View> */}

        <View style={styles.filterContainer}>
          <ScrollView horizontal showsHorizontalScrollIndicator={false}>
            {filters.map(filter => (
              <TouchableOpacity
                key={filter}
                style={[
                  styles.filterChip,

                  selectedFilter === filter && styles.filterChipSelected,
                ]}
                onPress={() => setSelectedFilter(filter)}
              >
                <Text
                  style={[
                    styles.filterChipText,

                    selectedFilter === filter && styles.filterChipTextSelected,
                  ]}
                >
                  {filter.replace('_', ' ')}
                </Text>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>

        <View style={styles.countContainer}>
          <Text style={styles.countText}>
            {filteredLeaves.length} leave{' '}
            {filteredLeaves.length === 1 ? 'request' : 'requests'}
          </Text>
        </View>

        {filteredLeaves.length === 0 && !loading ? (
          <View style={styles.emptyState}>
            <MaterialIcons name="inbox" size={64} color="#E0E0E0" />

            <Text style={styles.emptyStateText}>No leave requests</Text>

            <Text style={styles.emptyStateSubtext}>
              There are no{' '}
              {selectedFilter !== 'ALL'
                ? selectedFilter.toLowerCase().replace('_', ' ')
                : ''}{' '}
              leave requests at this time
            </Text>
          </View>
        ) : (
          <FlatList
            data={filteredLeaves}
            renderItem={renderLeaveCard}
            keyExtractor={item => item.id.toString()}
            contentContainerStyle={styles.listContent}
            showsVerticalScrollIndicator={false}
            refreshing={refreshing}
            onRefresh={handleRefresh}
            onEndReached={handleLoadMore}
            onEndReachedThreshold={0.3}
            ListFooterComponent={renderFooter}
          />
        )}

        {/* Action Modal */}

        <Modal
          visible={showActionModal}
          transparent={true}
          animationType="slide"
          onRequestClose={() => setShowActionModal(false)}
        >
          <View style={styles.modalOverlay}>
            <View style={styles.modalContent}>
              <View style={styles.modalHeader}>
                <Text style={styles.modalTitle}>
                  {actionType === 'REJECT'
                    ? 'Reject Leave'
                    : actionType === 'PARTIAL'
                    ? 'Partial Approval'
                    : 'Approve Leave'}
                </Text>

                <TouchableOpacity onPress={() => setShowActionModal(false)}>
                  <MaterialIcons name="close" size={24} color="#333" />
                </TouchableOpacity>
              </View>

              <ScrollView style={styles.modalBody}>
                {selectedLeave && (
                  <>
                    <View style={styles.modalSection}>
                      <Text style={styles.modalSectionTitle}>
                        Employee Details
                      </Text>

                      <Text style={styles.modalDetailText}>
                        {selectedLeave.name} ({selectedLeave.employeeCode})
                      </Text>

                      <Text style={styles.modalDetailSubtext}>
                        {getLeaveTypeText(selectedLeave.leaveType)} •{' '}
                        {selectedLeave.requestedDays} days requested
                      </Text>
                    </View>

                    {actionType !== 'REJECT' && (
                      <View style={styles.modalSection}>
                        <Text style={styles.modalSectionTitle}>
                          {actionType === 'PARTIAL'
                            ? 'Approved Duration'
                            : 'Leave Duration'}
                        </Text>

                        <View style={styles.dateInputContainer}>
                          <View style={styles.halfInput}>
                            <Text style={styles.inputLabel}>From Date</Text>

                            <TouchableOpacity
                              style={[
                                styles.dateInput,

                                actionType === 'APPROVE' &&
                                  styles.dateInputDisabled,
                              ]}
                              onPress={() =>
                                actionType === 'PARTIAL' &&
                                setShowFromDatePicker(true)
                              }
                              disabled={actionType === 'APPROVE'}
                            >
                              <Text style={styles.dateInputText}>
                                {formatDate(approvedFromDate)}
                              </Text>

                              {actionType === 'PARTIAL' && (
                                <MaterialIcons
                                  name="calendar-today"
                                  size={20}
                                  color="#666"
                                />
                              )}
                            </TouchableOpacity>
                          </View>

                          <View style={styles.halfInput}>
                            <Text style={styles.inputLabel}>To Date</Text>

                            <TouchableOpacity
                              style={[
                                styles.dateInput,

                                actionType === 'APPROVE' &&
                                  styles.dateInputDisabled,
                              ]}
                              onPress={() =>
                                actionType === 'PARTIAL' &&
                                setShowToDatePicker(true)
                              }
                              disabled={actionType === 'APPROVE'}
                            >
                              <Text style={styles.dateInputText}>
                                {formatDate(approvedToDate)}
                              </Text>

                              {actionType === 'PARTIAL' && (
                                <MaterialIcons
                                  name="calendar-today"
                                  size={20}
                                  color="#666"
                                />
                              )}
                            </TouchableOpacity>
                          </View>
                        </View>

                        <View style={styles.daysInfo}>
                          <Text style={styles.daysInfoText}>
                            Approved Days:{' '}
                            <Text style={styles.daysInfoValue}>
                              {approvedDays}
                            </Text>
                          </Text>

                          {actionType === 'PARTIAL' &&
                            selectedLeave.requestedDays !== approvedDays && (
                              <Text style={styles.daysWarning}>
                                Original request: {selectedLeave.requestedDays}{' '}
                                days
                              </Text>
                            )}
                        </View>

                        {showFromDatePicker && (
                          <DateTimePicker
                            value={approvedFromDate}
                            mode="date"
                            display="default"
                            onChange={onFromDateChange}
                            minimumDate={new Date(selectedLeave.fromDate)}
                            maximumDate={new Date(selectedLeave.toDate)}
                          />
                        )}

                        {showToDatePicker && (
                          <DateTimePicker
                            value={approvedToDate}
                            mode="date"
                            display="default"
                            onChange={onToDateChange}
                            minimumDate={approvedFromDate}
                            maximumDate={new Date(selectedLeave.toDate)}
                          />
                        )}
                      </View>
                    )}

                    <View style={styles.modalSection}>
                      <Text style={styles.modalSectionTitle}>
                        {actionType === 'REJECT'
                          ? 'Reason for Rejection *'
                          : 'Comment'}

                        {actionType === 'PARTIAL' && ' *'}
                      </Text>

                      <TextInput
                        style={styles.commentInput}
                        placeholder={
                          actionType === 'REJECT'
                            ? 'Enter reason for rejection...'
                            : actionType === 'PARTIAL'
                            ? 'Enter reason for partial approval...'
                            : 'Enter comment (optional)...'
                        }
                        value={comment}
                        onChangeText={setComment}
                        multiline
                        numberOfLines={4}
                        textAlignVertical="top"
                        placeholderTextColor="#999"
                      />
                    </View>
                  </>
                )}
              </ScrollView>

              <View style={styles.modalFooter}>
                <TouchableOpacity
                  style={styles.modalCancelButton}
                  onPress={() => setShowActionModal(false)}
                >
                  <Text style={styles.modalCancelButtonText}>Cancel</Text>
                </TouchableOpacity>

                <TouchableOpacity
                  style={[
                    styles.modalSubmitButton,

                    actionType === 'REJECT' && styles.modalRejectButton,

                    loading && styles.modalSubmitButtonDisabled,
                  ]}
                  onPress={submitAction}
                  disabled={loading}
                >
                  {loading ? (
                    <ActivityIndicator color="#fff" size="small" />
                  ) : (
                    <Text style={styles.modalSubmitButtonText}>
                      {actionType === 'REJECT'
                        ? 'Reject'
                        : actionType === 'PARTIAL'
                        ? 'Partial Approve'
                        : 'Approve'}
                    </Text>
                  )}
                </TouchableOpacity>
              </View>
            </View>
          </View>
        </Modal>
      </View>
    </SafeAreaView>
  );
};

export default LeaveApprovalScreen;

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F8F9FA',
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingBottom: 16,
    backgroundColor: '#fff',
    borderBottomWidth: 1,
    borderBottomColor: '#EEE',
  },
  headerTitle: {
    fontSize: 18,
    fontWeight: '700',
    color: '#1A1A1A',
    textAlign: 'center',
  },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  filterContainer: {
    backgroundColor: '#fff',
    paddingVertical: 12,
    paddingLeft: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#EEE',
  },
  filterChip: {
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 20,
    backgroundColor: '#F0F0F0',
    marginRight: 8,
  },
  filterChipSelected: {
    backgroundColor: '#007AFF',
  },
  filterChipText: {
    fontSize: 13,
    color: '#666',
    fontWeight: '500',
  },
  filterChipTextSelected: {
    color: '#fff',
  },
  countContainer: {
    paddingHorizontal: 16,
    paddingVertical: 10,
  },
  countText: {
    fontSize: 13,
    color: '#888',
  },
  listContent: {
    padding: 16,
    paddingBottom: 100,
  },
  footerLoader: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    paddingVertical: 20,
    gap: 10,
  },
  footerLoaderText: {
    fontSize: 13,
    color: '#888',
  },
  card: {
    backgroundColor: '#fff',
    borderRadius: 16,
    marginBottom: 16,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.05,
    shadowRadius: 8,
    elevation: 3,
  },
  cardHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    padding: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#F5F5F5',
  },
  employeeInfo: {
    flexDirection: 'row',
    alignItems: 'center',
    flex: 1,
  },
  avatarPlaceholder: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: '#E3F2FD',
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 12,
  },
  avatarText: {
    color: '#2196F3',
    fontWeight: 'bold',
    fontSize: 14,
  },
  employeeName: {
    fontSize: 15,
    fontWeight: '600',
    color: '#333',
  },
  employeeCode: {
    fontSize: 12,
    color: '#777',
    marginTop: 2,
  },
  statusBadge: {
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 12,
    alignSelf: 'flex-start',
  },
  statusText: {
    color: '#fff',
    fontSize: 10,
    fontWeight: '700',
    textTransform: 'uppercase',
  },
  cardBody: {
    padding: 16,
  },
  infoRow: {
    flexDirection: 'row',
    marginBottom: 12,
  },
  infoContent: {
    marginLeft: 12,
    flex: 1,
  },
  infoLabel: {
    fontSize: 11,
    color: '#999',
    textTransform: 'uppercase',
    letterSpacing: 0.5,
  },
  infoValue: {
    fontSize: 14,
    color: '#333',
    marginTop: 2,
    fontWeight: '500',
  },
  daysText: {
    fontSize: 13,
    color: '#007AFF',
    fontWeight: '600',
    marginTop: 2,
  },
  leaveTypeBadge: {
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 4,
    marginTop: 4,
    alignSelf: 'flex-start',
  },
  leaveTypeText: {
    fontSize: 12,
    fontWeight: '600',
  },
  approvalInfoBox: {
    backgroundColor: '#F0F7FF',
    borderRadius: 8,
    padding: 12,
    flexDirection: 'row',
    marginBottom: 16,
    borderLeftWidth: 4,
    borderLeftColor: '#2196F3',
  },
  approvalInfoContent: {
    marginLeft: 10,
    flex: 1,
  },
  approvalInfoTitle: {
    fontSize: 12,
    fontWeight: '700',
    color: '#2196F3',
  },
  approvalInfoText: {
    fontSize: 13,
    color: '#444',
    marginTop: 2,
  },
  approvalComment: {
    fontSize: 12,
    fontStyle: 'italic',
    color: '#666',
    marginTop: 4,
  },
  cardActions: {
    flexDirection: 'row',
    borderTopWidth: 1,
    borderTopColor: '#F5F5F5',
    padding: 12,
    justifyContent: 'space-around',
  },
  approveButton: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#4CAF50',
    paddingVertical: 8,
    paddingHorizontal: 16,
    borderRadius: 8,
  },
  approveButtonText: {
    color: '#fff',
    fontWeight: '600',
    marginLeft: 6,
  },
  rejectButton: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 8,
    paddingHorizontal: 16,
  },
  rejectButtonText: {
    color: '#F44336',
    fontWeight: '600',
    marginLeft: 6,
  },
  partialButton: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 8,
    paddingHorizontal: 16,
  },
  partialButtonText: {
    color: '#9C27B0',
    fontWeight: '600',
    marginLeft: 6,
  },
  // Modal Styles
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.5)',
    justifyContent: 'flex-end',
  },
  modalContent: {
    backgroundColor: '#fff',
    borderTopLeftRadius: 20,
    borderTopRightRadius: 20,
    maxHeight: '90%',
  },
  modalHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    padding: 20,
    borderBottomWidth: 1,
    borderBottomColor: '#EEE',
  },
  modalTitle: {
    fontSize: 18,
    fontWeight: 'bold',
  },
  modalBody: {
    padding: 20,
  },
  modalSection: {
    marginBottom: 20,
  },
  modalSectionTitle: {
    fontSize: 14,
    fontWeight: '600',
    color: '#666',
    marginBottom: 8,
  },
  modalDetailText: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
  },
  modalDetailSubtext: {
    fontSize: 13,
    color: '#666',
    marginTop: 4,
  },
  dateInputContainer: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  halfInput: {
    width: '48%',
  },
  inputLabel: {
    fontSize: 12,
    color: '#999',
    marginBottom: 4,
  },
  dateInput: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    borderWidth: 1,
    borderColor: '#DDD',
    padding: 12,
    borderRadius: 8,
  },
  dateInputDisabled: {
    backgroundColor: '#F5F5F5',
    borderColor: '#EEE',
  },
  dateInputText: {
    fontSize: 14,
  },
  commentInput: {
    borderWidth: 1,
    borderColor: '#DDD',
    borderRadius: 8,
    padding: 12,
    height: 100,
    fontSize: 14,
  },
  modalFooter: {
    flexDirection: 'row',
    padding: 20,
    borderTopWidth: 1,
    borderTopColor: '#EEE',
  },
  modalCancelButton: {
    flex: 1,
    padding: 15,
    alignItems: 'center',
  },
  modalCancelButtonText: {
    color: '#666',
    fontWeight: '600',
    fontSize: 16,
  },
  modalSubmitButton: {
    flex: 2,
    backgroundColor: '#007AFF',
    padding: 15,
    borderRadius: 12,
    alignItems: 'center',
  },
  modalRejectButton: {
    backgroundColor: '#F44336',
  },
  modalSubmitButtonDisabled: {
    opacity: 0.6,
  },
  modalSubmitButtonText: {
    color: '#fff',
    fontWeight: 'bold',
    fontSize: 16,
  },
  daysInfo: {
    marginTop: 12,
    padding: 10,
    backgroundColor: '#F9F9F9',
    borderRadius: 8,
  },
  daysInfoText: {
    fontSize: 14,
    color: '#333',
  },
  daysInfoValue: {
    fontWeight: 'bold',
    color: '#007AFF',
  },
  daysWarning: {
    fontSize: 11,
    color: '#FF9800',
    marginTop: 4,
  },
  emptyState: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 50,
  },
  emptyStateText: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#CCC',
    marginTop: 10,
  },
  emptyStateSubtext: {
    fontSize: 14,
    color: '#999',
    marginTop: 5,
    textAlign: 'center',
    paddingHorizontal: 40,
  },
});
