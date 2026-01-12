import React, {
  useState,
  useEffect,
  forwardRef,
  useImperativeHandle,
} from 'react';
import { View, Text, StyleSheet } from 'react-native';
import { getLeaveBalance } from '../api/api';
import { LeaveBalanceCard } from './LeaveBalanceCard';

const LeaveBalance = forwardRef((props, ref) => {
  const [leaveData, setLeaveData] = useState([]);
  const [loading, setLoading] = useState(false);

  const fetchLeaveBalance = async () => {
    try {
      setLoading(true);
      const data = await getLeaveBalance();
      const currentYear = new Date().getFullYear();

      const currentYearBalance = data.filter(item => item.year === 2026);
      setLeaveData(currentYearBalance);
      console.log(data);
    } catch (error) {
      console.log(error);
    } finally {
      setLoading(false);
    }
  };

  useImperativeHandle(ref, () => ({
    balance: fetchLeaveBalance,
  }));

  useEffect(() => {
    fetchLeaveBalance();
  }, []);

  return (
    <View style={styles.container}>
      <Text style={styles.header}>Leave Availability</Text>
      <View style={styles.cardContainer}>
        {leaveData.length > 0 ? (
          leaveData.map((item, index) => (
            <LeaveBalanceCard
              key={index}
              leaveType={item.leaveType}
              allocatedDays={item.allocatedDays}
              usedDays={item.usedDays}
              remainingDays={item.remainingDays}
            />
          ))
        ) : (
          <Text>{loading ? 'Loading...' : 'No leave data available'}</Text>
        )}
      </View>
    </View>
  );
});

export default LeaveBalance;

const styles = StyleSheet.create({
  container: {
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
  cardContainer: {},
});
