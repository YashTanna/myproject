import {
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
  ScrollView,
  RefreshControl,
} from 'react-native';
import React, { useEffect, useRef, useState } from 'react';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import LeaveBalance from '../components/LeaveBalance';
import LeaveRequestList from '../components/LeaveRequestList';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useFocusEffect } from '@react-navigation/native';
import config from 'react-native-config';

const HomeScreen = ({ navigation }) => {
  const leaveRef = useRef();
  const leaveBal = useRef();
  const [refreshing, setRefreshing] = useState(false);

  const onRefresh = async () => {
    if (leaveRef.current) {
      setRefreshing(true);
      await leaveBal.current.balance();
      await leaveRef.current.leave();
      setRefreshing(false);
    }
  };

  const refreshAll = async () => {
    setRefreshing(true);
    await leaveBal.current?.balance();
    await leaveRef.current?.leave();
    setRefreshing(false);
  };

  useFocusEffect(
    React.useCallback(() => {
      console.log('Inside the useFocusEffect.');
      leaveRef.current?.leave();
      leaveBal.current?.balance();
      console.log('Base Url : ', config.BACKEND_URL);
    }, []),
  );

  console.log(AsyncStorage.getItem('token'));

  return (
    <View style={styles.container}>
      {/* <View style={styles.header}>
        <View style={styles.headerLeft}>
          <Text style={styles.headerTitle}>Leave Management</Text>
        </View>
        <TouchableOpacity
          style={styles.addButton}
          onPress={() => {
            navigation.navigate('AddLeave');
          }}
        >
          <MaterialIcons name="add" size={24} color="#fff" />
        </TouchableOpacity>
      </View> */}
      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
        refreshControl={
          <RefreshControl refreshing={refreshing} onRefresh={onRefresh} />
        }
      >
        <LeaveBalance ref={leaveBal} />
        <View style={styles.divider} />
        <LeaveRequestList ref={leaveRef} onLeaveCancelled={refreshAll} />
      </ScrollView>
    </View>
  );
};

export default HomeScreen;

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F5F5F5',
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 16,
    backgroundColor: '#fff',
    borderBottomWidth: 1,
    borderBottomColor: '#E0E0E0',
  },
  headerLeft: {
    flex: 1,
  },
  headerTitle: {
    fontSize: 20,
    fontWeight: '600',
    color: '#333',
    marginBottom: 2,
  },
  headerSubtitle: {
    fontSize: 12,
    color: '#666',
  },
  addButton: {
    backgroundColor: '#007AFF',
    width: 48,
    height: 48,
    borderRadius: 24,
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#007AFF',
    shadowOffset: {
      width: 0,
      height: 4,
    },
    shadowOpacity: 0.3,
    shadowRadius: 4,
    elevation: 4,
  },
  scrollView: {
    flex: 1,
  },
  divider: {
    // height: 16,
    height: 10,
  },
});
