import React, { useState, useEffect } from 'react';
import {
  StyleSheet,
  View,
  Text,
  ScrollView,
  TouchableOpacity,
  TextInput,
  ActivityIndicator,
  Alert,
  Modal,
} from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import { getEmployeesBasic, markAttendanceOverride } from '../api/api';

const MarkAbsentScreen = ({ navigation }) => {
  const [employees, setEmployees] = useState([]);
  const [filteredEmployees, setFilteredEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [selectedDate, setSelectedDate] = useState(new Date());
  const [reason, setReason] = useState('');
  const [leaveDuration, setleaveDuration] = useState('FULL'); // FULL or HALF
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    fetchEmployees();
  }, []);

  useEffect(() => {
    filterEmployees();
  }, [searchQuery, employees]);

  const fetchEmployees = async () => {
    try {
      setLoading(true);
      const data = await getEmployeesBasic();
      setEmployees(data || []);
      setFilteredEmployees(data || []);
    } catch (error) {
      console.error('Error fetching employees:', error);
      Alert.alert('Error', 'Failed to load employees');
    } finally {
      setLoading(false);
    }
  };

  const filterEmployees = () => {
    if (!searchQuery.trim()) {
      setFilteredEmployees(employees);
      return;
    }

    const query = searchQuery.toLowerCase();
    const filtered = employees.filter(
      emp =>
        emp.fullName.toLowerCase().includes(query) ||
        emp.email.toLowerCase().includes(query) ||
        (emp.employeeCode && emp.employeeCode.toLowerCase().includes(query)) ||
        (emp.department && emp.department.toLowerCase().includes(query)),
    );
    setFilteredEmployees(filtered);
  };

  const handleEmployeeSelect = employee => {
    setSelectedEmployee(employee);
    setShowModal(true);
    setSelectedDate(new Date());
    setReason('');
    setleaveDuration('FULL');
  };

  const handleSubmit = async () => {
    if (!reason.trim()) {
      Alert.alert('Required', 'Please provide a reason for marking absent');
      return;
    }

    try {
      setSubmitting(true);

      const payload = {
        empId: selectedEmployee.id,
        date: formatDateForAPI(selectedDate),
        reason: reason.trim(),
        leaveDuration: leaveDuration, // FULL or HALF
      };

      console.log('payload : ', payload);

      await markAttendanceOverride(payload);

      const message =
        leaveDuration === 'HALF'
          ? `${
              selectedEmployee.fullName
            } has been marked as half day for ${formatDateDisplay(
              selectedDate,
            )}`
          : `${
              selectedEmployee.fullName
            } has been marked absent for ${formatDateDisplay(selectedDate)}`;

      Alert.alert('Success', message, [
        {
          text: 'OK',
          onPress: () => {
            setShowModal(false);
            setSelectedEmployee(null);
            setReason('');
          },
        },
      ]);
    } catch (error) {
      console.error('Error marking absent:', error);
      Alert.alert(
        'Error',
        error.response?.data?.message || 'Failed to mark employee absent',
      );
    } finally {
      setSubmitting(false);
    }
  };

  const formatDateForAPI = date => {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  };

  const formatDateDisplay = date => {
    return date.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    });
  };

  const changeDateBy = days => {
    const newDate = new Date(selectedDate);
    newDate.setDate(newDate.getDate() + days);
    setSelectedDate(newDate);
  };

  const resetToToday = () => {
    setSelectedDate(new Date());
  };

  const getInitials = name => {
    return name
      .split(' ')
      .map(n => n[0])
      .join('')
      .toUpperCase()
      .substring(0, 2);
  };

  if (loading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#007AFF" />
      </View>
    );
  }

  return (
    <View style={styles.container}>
      {/* Header */}
      {/* <View style={styles.header}>
        <TouchableOpacity onPress={() => navigation.goBack()}>
          <MaterialIcons name="arrow-back" size={24} color="#333" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Mark Absent</Text>
        <View style={{ width: 24 }} />
      </View> */}

      {/* Search Bar */}
      <View style={styles.searchContainer}>
        <MaterialIcons name="search" size={20} color="#999" />
        <TextInput
          style={styles.searchInput}
          placeholder="Search by name, email, or employee code..."
          value={searchQuery}
          onChangeText={setSearchQuery}
          placeholderTextColor="#999"
        />
        {searchQuery.length > 0 && (
          <TouchableOpacity onPress={() => setSearchQuery('')}>
            <MaterialIcons name="close" size={20} color="#999" />
          </TouchableOpacity>
        )}
      </View>

      {/* Employee List */}
      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
      >
        {filteredEmployees.length === 0 ? (
          <View style={styles.emptyContainer}>
            <MaterialIcons name="person-search" size={64} color="#CCC" />
            <Text style={styles.emptyText}>
              {searchQuery ? 'No employees found' : 'No employees available'}
            </Text>
          </View>
        ) : (
          <View style={styles.employeeList}>
            {filteredEmployees.map(employee => (
              <TouchableOpacity
                key={employee.id}
                style={styles.employeeCard}
                onPress={() => handleEmployeeSelect(employee)}
              >
                <View style={styles.employeeAvatar}>
                  {employee.profilePicture ? (
                    <Image
                      source={{ uri: employee.profilePicture }}
                      style={styles.avatarImage}
                    />
                  ) : (
                    <Text style={styles.avatarText}>
                      {getInitials(employee.fullName)}
                    </Text>
                  )}
                </View>

                <View style={styles.employeeInfo}>
                  <Text style={styles.employeeName}>{employee.fullName}</Text>
                  <Text style={styles.employeeEmail}>{employee.email}</Text>
                  {(employee.department || employee.designation) && (
                    <View style={styles.employeeMeta}>
                      {employee.department && (
                        <View style={styles.metaBadge}>
                          <MaterialIcons
                            name="business"
                            size={12}
                            color="#666"
                          />
                          <Text style={styles.metaText}>
                            {employee.department}
                          </Text>
                        </View>
                      )}
                      {employee.designation && (
                        <View style={styles.metaBadge}>
                          <MaterialIcons name="work" size={12} color="#666" />
                          <Text style={styles.metaText}>
                            {employee.designation}
                          </Text>
                        </View>
                      )}
                    </View>
                  )}
                  {employee.employeeCode && (
                    <Text style={styles.employeeCode}>
                      ID: {employee.employeeCode}
                    </Text>
                  )}
                </View>

                <MaterialIcons name="chevron-right" size={24} color="#CCC" />
              </TouchableOpacity>
            ))}
          </View>
        )}
      </ScrollView>

      {/* Mark Absent Modal */}
      <Modal
        visible={showModal}
        animationType="slide"
        transparent={true}
        onRequestClose={() => !submitting && setShowModal(false)}
      >
        <View style={styles.modalOverlay}>
          <View style={styles.modalContainer}>
            {/* Modal Header */}
            <View style={styles.modalHeader}>
              <Text style={styles.modalTitle}>Mark Absent</Text>
              <TouchableOpacity
                onPress={() => !submitting && setShowModal(false)}
                disabled={submitting}
              >
                <MaterialIcons name="close" size={24} color="#333" />
              </TouchableOpacity>
            </View>

            <ScrollView showsVerticalScrollIndicator={false}>
              {/* Selected Employee Info */}
              {selectedEmployee && (
                <View style={styles.selectedEmployeeCard}>
                  <View style={styles.employeeAvatar}>
                    {selectedEmployee.profilePicture ? (
                      <Image
                        source={{ uri: selectedEmployee.profilePicture }}
                        style={styles.avatarImage}
                      />
                    ) : (
                      <Text style={styles.avatarText}>
                        {getInitials(selectedEmployee.fullName)}
                      </Text>
                    )}
                  </View>
                  <View style={styles.selectedEmployeeInfo}>
                    <Text style={styles.selectedEmployeeName}>
                      {selectedEmployee.fullName}
                    </Text>
                    <Text style={styles.selectedEmployeeEmail}>
                      {selectedEmployee.email}
                    </Text>
                  </View>
                </View>
              )}

              {/* Attendance Type Selector */}
              <View style={styles.section}>
                <Text style={styles.sectionLabel}>
                  Attendance Type <Text style={styles.required}>*</Text>
                </Text>
                <View style={styles.leaveDurationContainer}>
                  <TouchableOpacity
                    style={[
                      styles.typeOption,
                      leaveDuration === 'FULL' && styles.typeOptionActive,
                    ]}
                    onPress={() => setleaveDuration('FULL')}
                    disabled={submitting}
                  >
                    <View style={styles.typeOptionContent}>
                      <MaterialIcons
                        name="event-busy"
                        size={24}
                        color={leaveDuration === 'FULL' ? '#fff' : '#F44336'}
                      />
                      <Text
                        style={[
                          styles.typeOptionText,
                          leaveDuration === 'FULL' &&
                            styles.typeOptionTextActive,
                        ]}
                      >
                        Full Day Absent
                      </Text>
                      <Text
                        style={[
                          styles.typeOptionDesc,
                          leaveDuration === 'FULL' &&
                            styles.typeOptionDescActive,
                        ]}
                      >
                        Complete day off
                      </Text>
                    </View>
                  </TouchableOpacity>

                  <TouchableOpacity
                    style={[
                      styles.typeOption,
                      leaveDuration === 'HALF' && styles.typeOptionActive,
                    ]}
                    onPress={() => setleaveDuration('HALF')}
                    disabled={submitting}
                  >
                    <View style={styles.typeOptionContent}>
                      <MaterialIcons
                        name="schedule"
                        size={24}
                        color={leaveDuration === 'HALF' ? '#fff' : '#FF9800'}
                      />
                      <Text
                        style={[
                          styles.typeOptionText,
                          leaveDuration === 'HALF' &&
                            styles.typeOptionTextActive,
                        ]}
                      >
                        Half Day
                      </Text>
                      <Text
                        style={[
                          styles.typeOptionDesc,
                          leaveDuration === 'HALF' &&
                            styles.typeOptionDescActive,
                        ]}
                      >
                        Late arrival/Early leave
                      </Text>
                    </View>
                  </TouchableOpacity>
                </View>
              </View>

              {/* Date Selector */}
              <View style={styles.section}>
                <Text style={styles.sectionLabel}>Absent Date</Text>
                <View style={styles.dateSelector}>
                  <TouchableOpacity
                    style={styles.dateButton}
                    onPress={() => changeDateBy(-1)}
                    disabled={submitting}
                  >
                    <MaterialIcons
                      name="chevron-left"
                      size={24}
                      color="#007AFF"
                    />
                  </TouchableOpacity>

                  <View style={styles.dateDisplay}>
                    <MaterialIcons name="event" size={20} color="#007AFF" />
                    <Text style={styles.dateText}>
                      {formatDateDisplay(selectedDate)}
                    </Text>
                  </View>

                  <TouchableOpacity
                    style={styles.dateButton}
                    onPress={() => changeDateBy(1)}
                    disabled={submitting}
                  >
                    <MaterialIcons
                      name="chevron-right"
                      size={24}
                      color="#007AFF"
                    />
                  </TouchableOpacity>
                </View>

                <TouchableOpacity
                  style={styles.todayButton}
                  onPress={resetToToday}
                  disabled={submitting}
                >
                  <Text style={styles.todayButtonText}>Today</Text>
                </TouchableOpacity>
              </View>

              {/* Reason Input */}
              <View style={styles.section}>
                <Text style={styles.sectionLabel}>
                  Reason <Text style={styles.required}>*</Text>
                </Text>
                <TextInput
                  style={styles.reasonInput}
                  placeholder="Enter reason for marking absent..."
                  value={reason}
                  onChangeText={setReason}
                  multiline
                  numberOfLines={4}
                  textAlignVertical="top"
                  placeholderTextColor="#999"
                  editable={!submitting}
                />
                <Text style={styles.characterCount}>{reason.length}/500</Text>
              </View>

              {/* Warning Box */}
              <View style={styles.warningBox}>
                <MaterialIcons name="warning" size={20} color="#FF9800" />
                <Text style={styles.warningText}>
                  {leaveDuration === 'HALF'
                    ? 'This will mark the employee as half day and may result in half-day salary deduction.'
                    : 'This will mark the employee as absent and may affect their salary calculation.'}
                </Text>
              </View>
            </ScrollView>

            {/* Action Buttons */}
            <View style={styles.modalActions}>
              <TouchableOpacity
                style={[styles.button, styles.cancelButton]}
                onPress={() => setShowModal(false)}
                disabled={submitting}
              >
                <Text style={styles.cancelButtonText}>Cancel</Text>
              </TouchableOpacity>

              <TouchableOpacity
                style={[
                  styles.button,
                  styles.submitButton,
                  submitting && styles.buttonDisabled,
                ]}
                onPress={handleSubmit}
                disabled={submitting || !reason.trim()}
              >
                {submitting ? (
                  <ActivityIndicator size="small" color="#fff" />
                ) : (
                  <Text style={styles.submitButtonText}>
                    {leaveDuration === 'HALF' ? 'Mark Half Day' : 'Mark Absent'}
                  </Text>
                )}
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </View>
  );
};

export default MarkAbsentScreen;

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F5F5F5' },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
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
  headerTitle: { fontSize: 20, fontWeight: '600', color: '#333' },
  searchContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#fff',
    paddingHorizontal: 16,
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#E0E0E0',
    gap: 8,
  },
  searchInput: { flex: 1, fontSize: 16, color: '#333', paddingVertical: 0 },
  scrollView: { flex: 1 },
  emptyContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    paddingVertical: 60,
  },
  emptyText: { fontSize: 16, color: '#999', marginTop: 16 },
  employeeList: { padding: 16, gap: 12 },
  employeeCard: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#fff',
    padding: 16,
    borderRadius: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05,
    shadowRadius: 2,
    elevation: 2,
  },
  employeeAvatar: {
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: '#007AFF',
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 12,
  },
  avatarImage: { width: 48, height: 48, borderRadius: 24 },
  avatarText: { fontSize: 16, fontWeight: '600', color: '#fff' },
  employeeInfo: { flex: 1, gap: 4 },
  employeeName: { fontSize: 16, fontWeight: '600', color: '#333' },
  employeeEmail: { fontSize: 14, color: '#666' },
  employeeMeta: { flexDirection: 'row', gap: 8, marginTop: 2 },
  metaBadge: { flexDirection: 'row', alignItems: 'center', gap: 4 },
  metaText: { fontSize: 12, color: '#666' },
  employeeCode: { fontSize: 12, color: '#999', marginTop: 2 },
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.5)',
    justifyContent: 'flex-end',
  },
  modalContainer: {
    backgroundColor: '#fff',
    borderTopLeftRadius: 24,
    borderTopRightRadius: 24,
    maxHeight: '90%',
    paddingBottom: 20,
  },
  modalHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 20,
    paddingVertical: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#E0E0E0',
  },
  modalTitle: { fontSize: 20, fontWeight: '600', color: '#333' },
  selectedEmployeeCard: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#F5F5F5',
    margin: 20,
    padding: 16,
    borderRadius: 12,
  },
  selectedEmployeeInfo: { flex: 1, marginLeft: 12 },
  selectedEmployeeName: { fontSize: 16, fontWeight: '600', color: '#333' },
  selectedEmployeeEmail: { fontSize: 14, color: '#666', marginTop: 2 },
  section: { paddingHorizontal: 20, marginBottom: 24 },
  sectionLabel: {
    fontSize: 14,
    fontWeight: '600',
    color: '#333',
    marginBottom: 12,
  },
  required: { color: '#F44336' },
  dateSelector: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    backgroundColor: '#F5F5F5',
    borderRadius: 12,
    padding: 8,
  },
  dateButton: { padding: 8 },
  dateDisplay: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    paddingHorizontal: 16,
  },
  dateText: { fontSize: 16, fontWeight: '500', color: '#333' },
  todayButton: {
    alignSelf: 'center',
    marginTop: 12,
    paddingVertical: 8,
    paddingHorizontal: 16,
  },
  todayButtonText: { fontSize: 14, color: '#007AFF', fontWeight: '500' },
  reasonInput: {
    backgroundColor: '#F5F5F5',
    borderRadius: 12,
    padding: 12,
    fontSize: 16,
    color: '#333',
    minHeight: 100,
    maxHeight: 150,
  },
  characterCount: {
    fontSize: 12,
    color: '#999',
    textAlign: 'right',
    marginTop: 4,
  },
  warningBox: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: 8,
    backgroundColor: '#FFF3E0',
    padding: 16,
    marginHorizontal: 20,
    borderRadius: 12,
    marginBottom: 20,
  },
  warningText: { flex: 1, fontSize: 14, color: '#E65100', lineHeight: 20 },
  modalActions: {
    flexDirection: 'row',
    gap: 12,
    paddingHorizontal: 20,
    paddingTop: 16,
  },
  button: {
    flex: 1,
    paddingVertical: 14,
    borderRadius: 12,
    alignItems: 'center',
    justifyContent: 'center',
  },
  cancelButton: { backgroundColor: '#F5F5F5' },
  cancelButtonText: { fontSize: 16, fontWeight: '600', color: '#666' },
  submitButton: { backgroundColor: '#007AFF' },
  submitButtonText: { fontSize: 16, fontWeight: '600', color: '#fff' },
  buttonDisabled: { backgroundColor: '#CCC' },
  leaveDurationContainer: { flexDirection: 'row', gap: 12 },
  typeOption: {
    flex: 1,
    backgroundColor: '#F5F5F5',
    borderRadius: 12,
    padding: 16,
    borderWidth: 2,
    borderColor: 'transparent',
  },
  typeOptionActive: { backgroundColor: '#007AFF', borderColor: '#007AFF' },
  typeOptionContent: { alignItems: 'center', gap: 8 },
  typeOptionText: {
    fontSize: 14,
    fontWeight: '600',
    color: '#333',
    textAlign: 'center',
  },
  typeOptionTextActive: { color: '#fff' },
  typeOptionDesc: { fontSize: 12, color: '#666', textAlign: 'center' },
  typeOptionDescActive: { color: 'rgba(255,255,255,0.8)' },
});
