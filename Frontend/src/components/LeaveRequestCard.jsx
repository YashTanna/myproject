// import React from 'react';
// import { View, Text, StyleSheet } from 'react-native';

// export const LeaveRequestCard = ({
//   leaveType,
//   fromDate,
//   toDate,
//   reason,
//   status,
//   requestedDays,
//   approvalDto = [],
// }) => {
//   // Format date to readable format
//   const formatDate = dateString => {
//     const date = new Date(dateString);
//     return date.toLocaleDateString('en-US', {
//       month: 'short',
//       day: 'numeric',
//       year: 'numeric',
//     });
//   };

//   // Format leave type
//   const formatLeaveType = type => {
//     return type.charAt(0) + type.slice(1).toLowerCase();
//   };

//   // Get status color
//   const getStatusColor = status => {
//     switch (status.toUpperCase()) {
//       case 'APPROVED':
//         return '#4CAF50';
//       case 'ACCEPTED':
//         return '#2196F3';
//       case 'PENDING':
//         return '#FF9800';
//       case 'REJECTED':
//         return '#F44336';
//       case 'PARTIALLY_APPROVED':
//         return '#9C27B0';
//       case 'CANCELED':
//       case 'CANCELLED':
//         return '#757575';
//       default:
//         return '#757575';
//     }
//   };

//   // Get status background color
//   const getStatusBgColor = status => {
//     switch (status.toUpperCase()) {
//       case 'APPROVED':
//         return '#E8F5E9';
//       case 'ACCEPTED':
//         return '#E3F2FD';
//       case 'PENDING':
//         return '#FFF3E0';
//       case 'REJECTED':
//         return '#FFEBEE';
//       case 'PARTIALLY_APPROVED':
//         return '#F3E5F5';
//       case 'CANCELLED':
//         return '#F5F5F5';
//       default:
//         return '#F5F5F5';
//     }
//   };

//   const approvalsToShow = approvalDto
//     // .filter(a => !a.rejected)
//     .sort((a, b) => new Date(a.approvedAt) - new Date(b.approvedAt));

//   return (
//     <View style={styles.card}>
//       <View style={styles.header}>
//         <View>
//           <Text style={styles.leaveType}>{formatLeaveType(leaveType)}</Text>
//           <Text style={styles.days}>
//             {requestedDays} {requestedDays === 1 ? 'Day' : 'Days'} Requested
//           </Text>
//         </View>
//         <View
//           style={[
//             styles.statusBadge,
//             { backgroundColor: getStatusBgColor(status) },
//           ]}
//         >
//           <Text style={[styles.statusText, { color: getStatusColor(status) }]}>
//             {status.replace(/_/g, ' ')}
//           </Text>
//         </View>
//       </View>

//       <View style={styles.dateContainer}>
//         <View style={styles.dateItem}>
//           <Text style={styles.dateLabel}>From</Text>
//           <Text style={styles.dateValue}>{formatDate(fromDate)}</Text>
//         </View>
//         <Text style={styles.dateSeparator}>→</Text>
//         <View style={styles.dateItem}>
//           <Text style={styles.dateLabel}>To</Text>
//           <Text style={styles.dateValue}>{formatDate(toDate)}</Text>
//         </View>
//       </View>

//       {/* ✅ Approval Details (HOD + HR) */}
//       {approvalsToShow.length > 0 && (
//         <View style={styles.approvalDetailsContainer}>
//           {approvalsToShow.map((approval, index) => (
//             <View key={approval.id} style={{ marginBottom: 12 }}>
//               <Text style={styles.approvalTitle}>
//                 {index === 0 ? 'HOD Approval' : 'HR Approval'}
//               </Text>

//               <Text style={styles.approvedDaysValue}>
//                 {approval.approvedDays}{' '}
//                 {approval.approvedDays === 1 ? 'Day' : 'Days'}
//               </Text>

//               {(approval.approvedPaidDays > 0 ||
//                 approval.approvedUnpaidDays > 0) && (
//                 <View style={styles.paidUnpaidRow}>
//                   {approval.approvedPaidDays > 0 && (
//                     <View style={styles.paidUnpaidItem}>
//                       <Text style={styles.paidUnpaidLabel}>Paid</Text>
//                       <Text
//                         style={[styles.paidUnpaidValue, { color: '#4CAF50' }]}
//                       >
//                         {approval.approvedPaidDays}
//                       </Text>
//                     </View>
//                   )}
//                   {approval.approvedUnpaidDays > 0 && (
//                     <View style={styles.paidUnpaidItem}>
//                       <Text style={styles.paidUnpaidLabel}>Unpaid</Text>
//                       <Text
//                         style={[styles.paidUnpaidValue, { color: '#FF9800' }]}
//                       >
//                         {approval.approvedUnpaidDays}
//                       </Text>
//                     </View>
//                   )}
//                 </View>
//               )}

//               <Text style={styles.approvedDateValue}>
//                 {formatDate(approval.approvedFrom)} →{' '}
//                 {formatDate(approval.approvedTo)}
//               </Text>

//               {approval.comment && (
//                 <View style={styles.commentContainer}>
//                   <Text style={styles.commentLabel}>Comment:</Text>
//                   <Text style={styles.commentText}>{approval.comment}</Text>
//                 </View>
//               )}
//             </View>
//           ))}
//         </View>
//       )}

//       {/* Reason */}
//       <View style={styles.reasonContainer}>
//         <Text style={styles.reasonLabel}>Reason:</Text>
//         <Text style={styles.reasonText}>{reason}</Text>
//       </View>
//     </View>
//   );
// };

// const styles = StyleSheet.create({
//   card: {
//     backgroundColor: '#fff',
//     borderRadius: 12,
//     padding: 16,
//     marginBottom: 12,
//     borderWidth: 1,
//     borderColor: '#E0E0E0',
//     shadowColor: '#000',
//     shadowOffset: {
//       width: 0,
//       height: 2,
//     },
//     shadowOpacity: 0.05,
//     shadowRadius: 3,
//     elevation: 2,
//   },
//   header: {
//     flexDirection: 'row',
//     justifyContent: 'space-between',
//     alignItems: 'flex-start',
//     marginBottom: 12,
//   },
//   leaveType: {
//     fontSize: 18,
//     fontWeight: '600',
//     color: '#333',
//     marginBottom: 4,
//   },
//   days: {
//     fontSize: 14,
//     color: '#666',
//   },
//   statusBadge: {
//     paddingHorizontal: 12,
//     paddingVertical: 6,
//     borderRadius: 16,
//   },
//   statusText: {
//     fontSize: 12,
//     fontWeight: '600',
//     textTransform: 'capitalize',
//   },
//   dateContainer: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     justifyContent: 'space-between',
//     marginBottom: 12,
//     paddingVertical: 8,
//     backgroundColor: '#F8F9FA',
//     borderRadius: 8,
//     paddingHorizontal: 12,
//   },
//   dateItem: {
//     flex: 1,
//   },
//   dateLabel: {
//     fontSize: 12,
//     color: '#666',
//     marginBottom: 4,
//   },
//   dateValue: {
//     fontSize: 14,
//     fontWeight: '500',
//     color: '#333',
//   },
//   dateSeparator: {
//     fontSize: 18,
//     color: '#999',
//     marginHorizontal: 8,
//   },
//   approvalDetailsContainer: {
//     backgroundColor: '#F0F7FF',
//     borderRadius: 8,
//     padding: 12,
//     marginBottom: 12,
//     borderLeftWidth: 3,
//     borderLeftColor: '#2196F3',
//   },
//   approvedDaysRow: {
//     flexDirection: 'row',
//     justifyContent: 'space-between',
//     alignItems: 'center',
//     marginBottom: 8,
//   },
//   approvedDaysItem: {
//     flex: 1,
//   },
//   approvedDaysLabel: {
//     fontSize: 12,
//     color: '#666',
//     marginBottom: 2,
//   },
//   approvedDaysValue: {
//     fontSize: 16,
//     fontWeight: '600',
//     color: '#2196F3',
//   },
//   differenceIndicator: {
//     backgroundColor: '#FFF3E0',
//     paddingHorizontal: 8,
//     paddingVertical: 4,
//     borderRadius: 4,
//   },
//   differenceText: {
//     fontSize: 11,
//     color: '#F57C00',
//     fontWeight: '500',
//   },
//   paidUnpaidRow: {
//     flexDirection: 'row',
//     gap: 16,
//     marginBottom: 8,
//   },
//   paidUnpaidItem: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     gap: 6,
//   },
//   paidUnpaidLabel: {
//     fontSize: 12,
//     color: '#666',
//   },
//   paidUnpaidValue: {
//     fontSize: 14,
//     fontWeight: '600',
//   },
//   approvedDateContainer: {
//     marginBottom: 8,
//   },
//   approvedDateLabel: {
//     fontSize: 12,
//     color: '#666',
//     marginBottom: 2,
//   },
//   approvedDateValue: {
//     fontSize: 13,
//     color: '#333',
//     fontWeight: '500',
//   },
//   commentContainer: {
//     backgroundColor: '#fff',
//     padding: 8,
//     borderRadius: 6,
//     marginTop: 4,
//   },
//   commentLabel: {
//     fontSize: 12,
//     fontWeight: '600',
//     color: '#666',
//     marginBottom: 4,
//   },
//   commentText: {
//     fontSize: 13,
//     color: '#333',
//     fontStyle: 'italic',
//   },
//   reasonContainer: {
//     flexDirection: 'row',
//     flexWrap: 'wrap',
//   },
//   reasonLabel: {
//     fontSize: 14,
//     fontWeight: '600',
//     color: '#666',
//     marginRight: 6,
//   },
//   reasonText: {
//     fontSize: 14,
//     color: '#333',
//     flex: 1,
//   },
// });

import React, { useState } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
} from 'react-native';
import { cancelLeave } from '../api/api';

export const LeaveRequestCard = ({
  id,
  leaveType,
  fromDate,
  toDate,
  reason,
  status,
  requestedDays,
  approvalDto = [],
  onCancelSuccess,
}) => {
  const [cancelling, setCancelling] = useState(false);

  // Format date to readable format
  const formatDate = dateString => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
    });
  };

  // Format leave type
  const formatLeaveType = type => {
    return type.charAt(0) + type.slice(1).toLowerCase();
  };

  // Get status color
  const getStatusColor = status => {
    switch (status.toUpperCase()) {
      case 'APPROVED':
        return '#4CAF50';
      case 'ACCEPTED':
        return '#2196F3';
      case 'PENDING':
        return '#FF9800';
      case 'REJECTED':
        return '#F44336';
      case 'PARTIALLY_APPROVED':
        return '#9C27B0';
      case 'CANCELED':
      case 'CANCELLED':
        return '#757575';
      default:
        return '#757575';
    }
  };

  // Get status background color
  const getStatusBgColor = status => {
    switch (status.toUpperCase()) {
      case 'APPROVED':
        return '#E8F5E9';
      case 'ACCEPTED':
        return '#E3F2FD';
      case 'PENDING':
        return '#FFF3E0';
      case 'REJECTED':
        return '#FFEBEE';
      case 'PARTIALLY_APPROVED':
        return '#F3E5F5';
      case 'CANCELLED':
        return '#F5F5F5';
      default:
        return '#F5F5F5';
    }
  };

  // Check if leave can be cancelled
  const canCancel = () => {
    const statusUpper = status.toUpperCase();

    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const startDate = new Date(fromDate);
    startDate.setHours(0, 0, 0, 0);

    const statusAllowed =
      statusUpper === 'PENDING' ||
      statusUpper === 'APPROVED' ||
      statusUpper === 'PARTIALLY_APPROVED' ||
      statusUpper === 'ACCEPTED';

    const beforeLeaveStarts = today < startDate;

    return statusAllowed && beforeLeaveStarts;
  };

  // Handle cancel leave
  const handleCancelLeave = () => {
    Alert.alert(
      'Cancel Leave Request',
      'Are you sure you want to cancel this leave request?',
      [
        {
          text: 'No',
          style: 'cancel',
        },
        {
          text: 'Yes, Cancel',
          style: 'destructive',
          onPress: confirmCancel,
        },
      ],
    );
  };

  const confirmCancel = async () => {
    try {
      setCancelling(true);

      // If this fails (400, 404, 500), it jumps straight to catch
      const data = await cancelLeave(id);

      // If we reach this line, it was a 2xx success
      Alert.alert('Success', 'Leave request cancelled successfully');
      if (onCancelSuccess) {
        onCancelSuccess();
      }
    } catch (error) {
      console.error('Error cancelling leave:', error);

      // Look for the error message sent by your Spring Boot/Node backend
      const serverMessage = error.response?.data?.message;
      const fallbackMessage =
        'Failed to cancel leave request. Please try again.';

      Alert.alert('Error', serverMessage || fallbackMessage);
    } finally {
      setCancelling(false);
    }
  };

  const approvalsToShow = approvalDto.sort(
    (a, b) => new Date(a.approvedAt) - new Date(b.approvedAt),
  );

  return (
    <View style={styles.card}>
      <View style={styles.header}>
        <View>
          <Text style={styles.leaveType}>{formatLeaveType(leaveType)}</Text>
          <Text style={styles.days}>
            {requestedDays} {requestedDays === 1 ? 'Day' : 'Days'} Requested
          </Text>
        </View>
        <View
          style={[
            styles.statusBadge,
            { backgroundColor: getStatusBgColor(status) },
          ]}
        >
          <Text style={[styles.statusText, { color: getStatusColor(status) }]}>
            {status.replace(/_/g, ' ')}
          </Text>
        </View>
      </View>

      <View style={styles.dateContainer}>
        <View style={styles.dateItem}>
          <Text style={styles.dateLabel}>From</Text>
          <Text style={styles.dateValue}>{formatDate(fromDate)}</Text>
        </View>
        <Text style={styles.dateSeparator}>→</Text>
        <View style={styles.dateItem}>
          <Text style={styles.dateLabel}>To</Text>
          <Text style={styles.dateValue}>{formatDate(toDate)}</Text>
        </View>
      </View>

      {/* Approval Details (HOD + HR) */}
      {approvalsToShow.length > 0 && (
        <View style={styles.approvalDetailsContainer}>
          {approvalsToShow.map((approval, index) => (
            <View key={approval.id} style={{ marginBottom: 12 }}>
              <Text style={styles.approvalTitle}>
                {index === 0 ? 'HOD Approval' : 'HR Approval'}
              </Text>

              <Text style={styles.approvedDaysValue}>
                {approval.approvedDays}{' '}
                {approval.approvedDays === 1 ? 'Day' : 'Days'}
              </Text>

              {(approval.approvedPaidDays > 0 ||
                approval.approvedUnpaidDays > 0) && (
                <View style={styles.paidUnpaidRow}>
                  {approval.approvedPaidDays > 0 && (
                    <View style={styles.paidUnpaidItem}>
                      <Text style={styles.paidUnpaidLabel}>Paid</Text>
                      <Text
                        style={[styles.paidUnpaidValue, { color: '#4CAF50' }]}
                      >
                        {approval.approvedPaidDays}
                      </Text>
                    </View>
                  )}
                  {approval.approvedUnpaidDays > 0 && (
                    <View style={styles.paidUnpaidItem}>
                      <Text style={styles.paidUnpaidLabel}>Unpaid</Text>
                      <Text
                        style={[styles.paidUnpaidValue, { color: '#FF9800' }]}
                      >
                        {approval.approvedUnpaidDays}
                      </Text>
                    </View>
                  )}
                </View>
              )}

              <Text style={styles.approvedDateValue}>
                {formatDate(approval.approvedFrom)} →{' '}
                {formatDate(approval.approvedTo)}
              </Text>

              {approval.comment && (
                <View style={styles.commentContainer}>
                  <Text style={styles.commentLabel}>Comment:</Text>
                  <Text style={styles.commentText}>{approval.comment}</Text>
                </View>
              )}
            </View>
          ))}
        </View>
      )}

      {/* Reason */}
      <View style={styles.reasonContainer}>
        <Text style={styles.reasonLabel}>Reason:</Text>
        <Text style={styles.reasonText}>{reason}</Text>
      </View>

      {/* Cancel Button */}
      {canCancel() && (
        <TouchableOpacity
          style={[
            styles.cancelButton,
            cancelling && styles.cancelButtonDisabled,
          ]}
          onPress={handleCancelLeave}
          disabled={cancelling}
        >
          {cancelling ? (
            <ActivityIndicator color="#fff" size="small" />
          ) : (
            <Text style={styles.cancelButtonText}>Cancel Leave</Text>
          )}
        </TouchableOpacity>
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  card: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
    borderWidth: 1,
    borderColor: '#E0E0E0',
    shadowColor: '#000',
    shadowOffset: {
      width: 0,
      height: 2,
    },
    shadowOpacity: 0.05,
    shadowRadius: 3,
    elevation: 2,
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: 12,
  },
  leaveType: {
    fontSize: 18,
    fontWeight: '600',
    color: '#333',
    marginBottom: 4,
  },
  days: {
    fontSize: 14,
    color: '#666',
  },
  statusBadge: {
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
  },
  statusText: {
    fontSize: 12,
    fontWeight: '600',
    textTransform: 'capitalize',
  },
  dateContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginBottom: 12,
    paddingVertical: 8,
    backgroundColor: '#F8F9FA',
    borderRadius: 8,
    paddingHorizontal: 12,
  },
  dateItem: {
    flex: 1,
  },
  dateLabel: {
    fontSize: 12,
    color: '#666',
    marginBottom: 4,
  },
  dateValue: {
    fontSize: 14,
    fontWeight: '500',
    color: '#333',
  },
  dateSeparator: {
    fontSize: 18,
    color: '#999',
    marginHorizontal: 8,
  },
  approvalDetailsContainer: {
    backgroundColor: '#F0F7FF',
    borderRadius: 8,
    padding: 12,
    marginBottom: 12,
    borderLeftWidth: 3,
    borderLeftColor: '#2196F3',
  },
  approvalTitle: {
    fontSize: 14,
    fontWeight: '600',
    color: '#2196F3',
    marginBottom: 6,
  },
  approvedDaysValue: {
    fontSize: 16,
    fontWeight: '600',
    color: '#2196F3',
    marginBottom: 6,
  },
  paidUnpaidRow: {
    flexDirection: 'row',
    gap: 16,
    marginBottom: 8,
  },
  paidUnpaidItem: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
  },
  paidUnpaidLabel: {
    fontSize: 12,
    color: '#666',
  },
  paidUnpaidValue: {
    fontSize: 14,
    fontWeight: '600',
  },
  approvedDateValue: {
    fontSize: 13,
    color: '#333',
    fontWeight: '500',
    marginBottom: 6,
  },
  commentContainer: {
    backgroundColor: '#fff',
    padding: 8,
    borderRadius: 6,
    marginTop: 4,
  },
  commentLabel: {
    fontSize: 12,
    fontWeight: '600',
    color: '#666',
    marginBottom: 4,
  },
  commentText: {
    fontSize: 13,
    color: '#333',
    fontStyle: 'italic',
  },
  reasonContainer: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    marginBottom: 12,
  },
  reasonLabel: {
    fontSize: 14,
    fontWeight: '600',
    color: '#666',
    marginRight: 6,
  },
  reasonText: {
    fontSize: 14,
    color: '#333',
    flex: 1,
  },
  cancelButton: {
    backgroundColor: '#F44336',
    paddingVertical: 12,
    paddingHorizontal: 16,
    borderRadius: 8,
    alignItems: 'center',
    marginTop: 8,
  },
  cancelButtonDisabled: {
    backgroundColor: '#FFCDD2',
  },
  cancelButtonText: {
    color: '#fff',
    fontSize: 14,
    fontWeight: '600',
  },
});
