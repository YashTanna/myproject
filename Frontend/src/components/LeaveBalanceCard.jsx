import React from 'react';
import { View, Text, StyleSheet } from 'react-native';

export const LeaveBalanceCard = ({ leaveType, allocatedDays, usedDays, remainingDays }) => {
  // Format leave type for display
  const formatLeaveType = (type) => {
    return type.charAt(0) + type.slice(1).toLowerCase();
  };

  return (
    <View style={styles.card}>
      <Text style={styles.leaveType}>{formatLeaveType(leaveType)}</Text>
      
      <View style={styles.infoRow}>
        <View style={styles.infoItem}>
          <Text style={styles.value}>{allocatedDays}</Text>
          <Text style={styles.label}>Allocated</Text>
        </View>
        
        <View style={styles.infoItem}>
          <Text style={styles.value}>{usedDays}</Text>
          <Text style={styles.label}>Used</Text>
        </View>
        
        <View style={styles.infoItem}>
          <Text style={[styles.value, styles.remainingValue]}>{remainingDays}</Text>
          <Text style={styles.label}>Remaining</Text>
        </View>
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  card: {
    backgroundColor: '#f8f9fa',
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
    shadowColor: '#000',
    shadowOffset: {
      width: 0,
      height: 2,
    },
    shadowOpacity: 0.1,
    shadowRadius: 3,
    elevation: 3,
  },
  leaveType: {
    fontSize: 18,
    fontWeight: '600',
    color: '#333',
    marginBottom: 12,
  },
  infoRow: {
    flexDirection: 'row',
    justifyContent: 'space-around',
  },
  infoItem: {
    alignItems: 'center',
    flex: 1,
  },
  value: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#333',
    marginBottom: 4,
  },
  remainingValue: {
    color: '#4CAF50',
  },
  label: {
    fontSize: 12,
    color: '#666',
    textAlign: 'center',
  },
});