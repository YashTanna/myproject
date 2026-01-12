import React, {
  forwardRef,
  useEffect,
  useImperativeHandle,
  useState,
} from 'react';
import { View, Text, StyleSheet } from 'react-native';
import { LeaveRequestCard } from './LeaveRequestCard';
import { getLeaveRequests } from '../api/api';

const LeaveRequestList = forwardRef(({ onLeaveCancelled }, ref) => {
  const [leaveData, setLeaveData] = useState([]);
  const [loading, setLoading] = useState(false);

  // const STATUS_PRIORITY = {
  //   HOD_PENDING: 1,
  //   APPROVED: 2,
  //   PARTIALLY_APPROVED: 2,
  //   REJECTED: 3,
  //   CANCELLED: 99,
  // };
  const STATUS_PRIORITY = {
    HOD_PENDING: 1,
    APPROVED: 2,
    HOD_PARTIALLY_APPROVED: 1,
    REJECTED: 3,
    CANCELLED: 99,
    HOD_APPROVED: 2,
    HOD_REJECTED: 3,
    PARTIALLY_APPROVED: 2,
  };

  const sortLeaves = data => {
    return [...data].sort((a, b) => {
      const statusDiff = STATUS_PRIORITY[a.status] - STATUS_PRIORITY[b.status];

      if (statusDiff !== 0) return statusDiff;

      return new Date(b.fromDate) - new Date(a.fromDate);
    });
  };

  const fetchLeaveData = async () => {
    try {
      setLoading(true);
      const data = await getLeaveRequests();
      setLeaveData(sortLeaves(data));
      console.log(data);
    } catch (error) {
      console.log(error);
    } finally {
      setLoading(false);
    }
  };

  useImperativeHandle(ref, () => ({
    leave: fetchLeaveData,
  }));

  useEffect(() => {
    fetchLeaveData();
  }, []);

  const handleCancelSuccess = () => {
    // Refresh the leave list after successful cancellation
    onLeaveCancelled();
  };

  if (!leaveData || leaveData.length === 0) {
    return (
      <View style={styles.emptyContainer}>
        <Text style={styles.emptyText}>No leave requests found</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <Text style={styles.header}>Leave Requests</Text>
      {leaveData.map(item => (
        <LeaveRequestCard
          key={item.id}
          id={item.id}
          leaveType={item.leaveType}
          fromDate={item.fromDate}
          toDate={item.toDate}
          reason={item.reason}
          status={item.status}
          requestedDays={item.RequestedDays}
          approvalDto={item.approvalDto}
          onCancelSuccess={handleCancelSuccess}
        />
      ))}
    </View>
  );
});

export default LeaveRequestList;

const styles = StyleSheet.create({
  container: {
    flex: 1,
    paddingHorizontal: 16,
    backgroundColor: '#fff',
  },
  header: {
    fontSize: 20,
    fontWeight: '600',
    marginBottom: 16,
    color: '#333',
    marginTop: 5,
  },
  emptyContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    paddingVertical: 40,
  },
  emptyText: {
    fontSize: 16,
    color: '#999',
  },
});
