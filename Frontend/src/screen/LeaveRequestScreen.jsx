import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  TextInput,
  ScrollView,
  Alert,
} from 'react-native';
import DateTimePicker from '@react-native-community/datetimepicker';
import { createLeaveRequest } from '../api/api';
import { useState } from 'react';

const AddLeaveScreen = ({ navigation }) => {
  const [leaveType, setLeaveType] = useState('');
  const [leaveDuration, setLeaveDuration] = useState('FULL');
  const [fromDate, setFromDate] = useState(new Date());
  const [toDate, setToDate] = useState(new Date());
  const [reason, setReason] = useState('');
  const [showFromDatePicker, setShowFromDatePicker] = useState(false);
  const [showToDatePicker, setShowToDatePicker] = useState(false);

  const leaveTypes = ['CL', 'SL', 'PL', 'LWP'];
  const leaveDurations = ['FULL', 'HALF'];

  const getLeaveTypeText = type => {
    const map = { CL: 'CL', SL: 'SL', PL: 'PL', LWP: 'LWP' };
    return map[type] || type;
  };

  const formatDate = date => {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  };

  const formatDisplayDate = date => {
    return date.toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
    });
  };

  // ✅ Corrected handler for Android
  const onFromDateChange = (event, selectedDate) => {
    setShowFromDatePicker(false); // Close picker immediately on Android

    if (event.type === 'set' && selectedDate) {
      setFromDate(selectedDate);
      // Sync ToDate if it's now invalid or if it's a Half Day
      if (leaveDuration === 'HALF' || selectedDate > toDate) {
        setToDate(selectedDate);
      }
    }
  };

  // ✅ Corrected handler for Android
  const onToDateChange = (event, selectedDate) => {
    setShowToDatePicker(false); // Close picker immediately on Android

    if (event.type === 'set' && selectedDate) {
      setToDate(selectedDate);
    }
  };

  const handleDurationChange = duration => {
    setLeaveDuration(duration);
    if (duration === 'HALF') {
      setToDate(fromDate);
    }
  };

  const handleSubmit = async () => {
    if (!leaveType) {
      Alert.alert('Error', 'Please select a leave type');
      return;
    }
    if (!reason.trim()) {
      Alert.alert('Error', 'Please enter a reason');
      return;
    }

    const leaveData = {
      leaveType,
      fromDate: formatDate(fromDate),
      toDate:
        leaveDuration === 'HALF' ? formatDate(fromDate) : formatDate(toDate),
      reason: reason.trim(),
      leaveDuration,
    };

    try {
      await createLeaveRequest(leaveData);
      Alert.alert('Success', 'Leave request submitted successfully!', [
        { text: 'OK', onPress: () => navigation.goBack() },
      ]);
    } catch (error) {
      const message =
        error?.response?.data?.message ||
        error?.message ||
        'Something went wrong.';
      Alert.alert('Error', message);
    }
  };

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.headerTitle}>Take Leave</Text>
      </View>

      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.section}>
          <Text style={styles.label}>Leave Type</Text>
          <View style={styles.leaveTypeContainer}>
            {leaveTypes.map(type => (
              <TouchableOpacity
                key={type}
                style={[
                  styles.leaveTypeButton,
                  leaveType === type && styles.leaveTypeButtonActive,
                ]}
                onPress={() => setLeaveType(type)}
              >
                <Text
                  style={[
                    styles.leaveTypeText,
                    leaveType === type && styles.leaveTypeTextActive,
                  ]}
                >
                  {getLeaveTypeText(type)}
                </Text>
              </TouchableOpacity>
            ))}
          </View>
        </View>

        <View style={styles.section}>
          <Text style={styles.label}>Leave Duration</Text>
          <View style={styles.leaveTypeContainer}>
            {leaveDurations.map(duration => (
              <TouchableOpacity
                key={duration}
                style={[
                  styles.leaveTypeButton,
                  leaveDuration === duration && styles.leaveTypeButtonActive,
                ]}
                onPress={() => handleDurationChange(duration)}
              >
                <Text
                  style={[
                    styles.leaveTypeText,
                    leaveDuration === duration && styles.leaveTypeTextActive,
                  ]}
                >
                  {duration === 'FULL' ? 'Full Day' : 'Half Day'}
                </Text>
              </TouchableOpacity>
            ))}
          </View>
        </View>

        <View style={styles.card}>
          <View style={styles.dateRow}>
            <TouchableOpacity
              style={styles.dateItem}
              onPress={() => setShowFromDatePicker(true)}
            >
              <Text style={styles.dateLabel}>
                {leaveDuration === 'HALF' ? 'Date' : 'From'}
              </Text>
              <View style={styles.dateValueContainer}>
                <Text style={styles.dateValue}>
                  {formatDisplayDate(fromDate)}
                </Text>
              </View>
            </TouchableOpacity>

            {leaveDuration === 'FULL' && (
              <>
                <Text style={styles.arrow}>→</Text>
                <TouchableOpacity
                  style={styles.dateItem}
                  onPress={() => setShowToDatePicker(true)}
                >
                  <Text style={styles.dateLabel}>To</Text>
                  <View style={styles.dateValueContainer}>
                    <Text style={styles.dateValue}>
                      {formatDisplayDate(toDate)}
                    </Text>
                  </View>
                </TouchableOpacity>
              </>
            )}
          </View>
        </View>

        {showFromDatePicker && (
          <DateTimePicker
            value={fromDate}
            mode="date"
            display="calendar"
            onChange={onFromDateChange}
            minimumDate={new Date()}
          />
        )}

        {showToDatePicker && leaveDuration === 'FULL' && (
          <DateTimePicker
            value={toDate >= fromDate ? toDate : fromDate}
            mode="date"
            display="calendar"
            onChange={onToDateChange}
            minimumDate={fromDate}
          />
        )}

        <View style={styles.section}>
          <Text style={styles.label}>Reason</Text>
          <TextInput
            style={styles.reasonInput}
            placeholder="Enter reason for leave"
            value={reason}
            onChangeText={setReason}
            multiline
            numberOfLines={4}
            textAlignVertical="top"
            placeholderTextColor="#999"
          />
        </View>

        <TouchableOpacity style={styles.submitButton} onPress={handleSubmit}>
          <Text style={styles.submitButtonText}>Submit Leave Request</Text>
        </TouchableOpacity>

        <View style={styles.infoBox}>
          <Text style={styles.infoText}>
            💡 Your leave request will be sent for approval. You'll be notified
            once it's reviewed.
          </Text>
        </View>
      </ScrollView>
    </View>
  );
};

export default AddLeaveScreen;

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#fff',
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#E0E0E0',
    alignContent: 'center',
  },
  backButton: {
    fontSize: 16,
    color: '#007AFF',
    marginRight: 16,
  },
  headerTitle: {
    fontSize: 20,
    fontWeight: '600',
    color: '#333',
    alignContent: 'center',
  },
  scrollView: {
    flex: 1,
    paddingHorizontal: 16,
  },
  section: {
    marginTop: 24,
  },
  label: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 12,
  },
  leaveTypeContainer: {
    flexDirection: 'row',
    gap: 12,
  },
  leaveTypeButton: {
    flex: 1,
    paddingVertical: 12,
    paddingHorizontal: 16,
    borderRadius: 8,
    backgroundColor: '#F5F5F5',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    alignItems: 'center',
  },
  leaveTypeButtonActive: {
    backgroundColor: '#E3F2FD',
    borderColor: '#007AFF',
  },
  leaveTypeText: {
    fontSize: 14,
    fontWeight: '500',
    color: '#666',
  },
  leaveTypeTextActive: {
    color: '#007AFF',
    fontWeight: '600',
  },
  card: {
    marginTop: 24,
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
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
  dateRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  dateItem: {
    flex: 1,
  },
  dateLabel: {
    fontSize: 12,
    color: '#666',
    marginBottom: 8,
  },
  dateValueContainer: {
    paddingVertical: 8,
    paddingHorizontal: 12,
    backgroundColor: '#F8F9FA',
    borderRadius: 6,
  },
  dateValue: {
    fontSize: 16,
    fontWeight: '500',
    color: '#333',
  },
  arrow: {
    fontSize: 18,
    color: '#999',
    marginHorizontal: 12,
  },
  reasonInput: {
    borderWidth: 1,
    borderColor: '#E0E0E0',
    borderRadius: 8,
    padding: 12,
    fontSize: 16,
    color: '#333',
    backgroundColor: '#F8F9FA',
    minHeight: 100,
  },
  submitButton: {
    marginTop: 32,
    backgroundColor: '#007AFF',
    paddingVertical: 16,
    borderRadius: 8,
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
  submitButtonText: {
    fontSize: 16,
    fontWeight: '600',
    color: '#fff',
  },
  infoBox: {
    marginTop: 16,
    marginBottom: 32,
    padding: 16,
    backgroundColor: '#F0F8FF',
    borderRadius: 8,
    borderLeftWidth: 4,
    borderLeftColor: '#007AFF',
  },
  infoText: {
    fontSize: 14,
    color: '#666',
    lineHeight: 20,
  },
});
