import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  TextInput,
  ScrollView,
  Alert,
  Modal,
  ActivityIndicator,
} from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import DateTimePicker from '@react-native-community/datetimepicker';
import { createEmployee, getAllManager } from '../../api/api';

const AddEmployeeScreen = ({ navigation }) => {
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [department, setDepartment] = useState('');
  const [designation, setDesignation] = useState('');
  const [employeeCode, setEmployeeCode] = useState('');
  const [password, setPassword] = useState('');
  const [isPasswordManual, setIsPasswordManual] = useState(false);
  const [dateOfJoining, setDateOfJoining] = useState(new Date());
  const [dateOfBirth, setDateOfBirth] = useState(new Date());
  const [gender, setGender] = useState('');
  const [baseSalary, setBaseSalary] = useState('');
  const [selectedRoles, setSelectedRoles] = useState(['EMPLOYEE']);
  const [selectedManager, setSelectedManager] = useState(null);
  const [managers, setManagers] = useState([]);
  const [showManagerModal, setShowManagerModal] = useState(false);

  const [street, setStreet] = useState('');
  const [city, setCity] = useState('');
  const [state, setState] = useState('');
  const [pincode, setPincode] = useState('');
  const [country, setCountry] = useState('India');

  const [emergencyName, setEmergencyName] = useState('');
  const [emergencyRelationship, setEmergencyRelationship] = useState('');
  const [emergencyPhone, setEmergencyPhone] = useState('');

  const [showDOJPicker, setShowDOJPicker] = useState(false);
  const [showDOBPicker, setShowDOBPicker] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [showSuccessModal, setShowSuccessModal] = useState(false);
  const [createdEmployee, setCreatedEmployee] = useState(null);

  const availableRoles = ['EMPLOYEE', 'HR', 'ADMIN', 'HOD', 'MANAGER'];
  const departments = ['IT', 'HR', 'Finance', 'HOD', 'Sales', 'Production'];
  const genders = ['MALE', 'FEMALE', 'OTHER'];

  useEffect(() => {
    fetchManagers();
  }, []);

  const fetchManagers = async () => {
    try {
      const data = await getAllManager();
      setManagers(data);
    } catch (error) {
      console.error('Error fetching managers:', error);
    }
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

  const validateEmail = email => {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    // const companyEmailRegex = /^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/;
    return emailRegex.test(email);
  };

  const validatePhone = phone => {
    const phoneRegex = /^[6-9][0-9]{9}$/;
    return phoneRegex.test(phone);
  };

  const generatePasswordFromEmail = email => {
    const username = email.split('@')[0];
    return `${username}@123`;
  };

  const handleEmailChange = text => {
    setEmail(text);
    if (!isPasswordManual && text.includes('@')) {
      const generatedPassword = generatePasswordFromEmail(text);
      setPassword(generatedPassword);
    }
  };

  const handlePasswordChange = text => {
    setPassword(text);
    setIsPasswordManual(true);
  };

  const resetToAutoPassword = () => {
    if (email.includes('@')) {
      const generatedPassword = generatePasswordFromEmail(email);
      setPassword(generatedPassword);
      setIsPasswordManual(false);
      Alert.alert(
        'Password Reset',
        'Password has been reset to auto-generated format',
      );
    }
  };

  const toggleRole = role => {
    if (selectedRoles.includes(role)) {
      if (selectedRoles.length > 1) {
        setSelectedRoles(selectedRoles.filter(r => r !== role));
      } else {
        Alert.alert('Error', 'At least one role must be selected');
      }
    } else {
      setSelectedRoles([...selectedRoles, role]);
    }
  };

  const onDOJChange = (event, selectedDate) => {
    setShowDOJPicker(false);
    if (selectedDate) {
      setDateOfJoining(selectedDate);
    }
  };

  const onDOBChange = (event, selectedDate) => {
    setShowDOBPicker(false);
    if (selectedDate) {
      setDateOfBirth(selectedDate);
    }
  };

  function normalizeIndianPhone(input) {
    let phone = input.replace(/\s+/g, '');

    // Remove country code if present
    if (phone.startsWith('+91')) {
      phone = phone.slice(3);
    } else if (phone.startsWith('91') && phone.length > 10) {
      phone = phone.slice(2);
    }

    // Must now be 10 digits starting with 6–9
    if (!/^[6-9]\d{9}$/.test(phone)) {
      return null; // invalid
    }

    return '+91' + phone;
  }

  const handleSubmit = async () => {
    if (!firstName.trim() || !lastName.trim()) {
      Alert.alert('Error', 'Please enter first name and last name');
      return;
    }

    if (!email.trim() || !validateEmail(email)) {
      Alert.alert('Error', 'Please enter a valid email address');
      return;
    }

    if (!phone.trim() || !validatePhone(phone)) {
      Alert.alert('Error', 'Please enter a valid phone number (+91XXXXXXXXXX)');
      return;
    }

    if (!department || !designation.trim()) {
      Alert.alert('Error', 'Please enter department and designation');
      return;
    }

    if (!employeeCode.trim()) {
      Alert.alert('Error', 'Please enter employee code');
      return;
    }

    if (!password.trim() || password.length < 6) {
      Alert.alert('Error', 'Password must be at least 6 characters');
      return;
    }

    if (!gender) {
      Alert.alert('Error', 'Please select gender');
      return;
    }

    if (!baseSalary.trim() || isNaN(baseSalary) || Number(baseSalary) <= 0) {
      Alert.alert('Error', 'Please enter a valid salary');
      return;
    }

    if (!emergencyName.trim() || !emergencyPhone.trim()) {
      Alert.alert('Error', 'Please enter emergency contact details');
      return;
    }

    const employeeData = {
      firstName: firstName.trim(),
      lastName: lastName.trim(),
      email: email.trim().toLowerCase(),
      phone: normalizeIndianPhone(phone.trim()),
      profilePhoto: '',
      department,
      designation: designation.trim(),
      employeeCode: employeeCode.trim().toUpperCase(),
      passwordHash: password,
      dateOfJoining: formatDate(dateOfJoining),
      dateOfBirth: formatDate(dateOfBirth),
      gender,
      address: {
        street: street.trim(),
        city: city.trim(),
        state: state.trim(),
        pincode: pincode.trim(),
        country: country.trim(),
      },
      emergencyContact: [
        {
          name: emergencyName.trim(),
          relationship: emergencyRelationship.trim(),
          phone: normalizeIndianPhone(emergencyPhone.trim()),
        },
      ],
      baseSalary: Number(baseSalary),
      managerDto: selectedManager,
      role: selectedRoles,
    };

    try {
      setLoading(true);

      const data = await createEmployee(employeeData);
      if (data) {
        setCreatedEmployee(data);
        setShowSuccessModal(true);
        clearForm();
      } else {
        Alert.alert('Error', data.message || 'Failed to create employee');
      }
    } catch (error) {
      if (
        error.response?.status === 400 &&
        error.response.data?.errorMessages
      ) {
        const errors = error.response.data.errorMessages;
        const message = Object.values(errors).join('\n');
        Alert.alert('Validation Error', message);
      } else if (error.response?.data) {
        console.log('Full Object :', error.response?.data);

        Alert.alert('Error', error.response.data.message);
      } else {
        Alert.alert('Error', 'Something went wrong..');
      }
    } finally {
      setLoading(false);
    }
  };

  const clearForm = () => {
    setFirstName('');
    setLastName('');
    setEmail('');
    setPhone('');
    setDepartment('');
    setDesignation('');
    setEmployeeCode('');
    setPassword('');
    setDateOfJoining(new Date());
    setDateOfBirth(new Date());
    setGender('');
    setBaseSalary('');
    setSelectedRoles(['EMPLOYEE']);
    setSelectedManager(null);
    setStreet('');
    setCity('');
    setState('');
    setPincode('');
    setCountry('India');
    setEmergencyName('');
    setEmergencyRelationship('');
    setEmergencyPhone('');
    setIsPasswordManual(false);
  };

  const handleModalClose = () => {
    setShowSuccessModal(false);
  };

  const formatSalary = salary => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0,
    }).format(salary);
  };

  return (
    <View style={styles.container}>
      {/* <View style={styles.header}>
        <Text style={styles.headerTitle}>Add Employee</Text>
        <View style={{ width: 24 }} />
      </View> */}

      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Personal Information</Text>

          <View style={styles.row}>
            <View style={styles.halfInput}>
              <Text style={styles.label}>First Name *</Text>
              <TextInput
                style={styles.input}
                placeholder="Enter first name"
                value={firstName}
                onChangeText={setFirstName}
                placeholderTextColor="#999"
              />
            </View>

            <View style={styles.halfInput}>
              <Text style={styles.label}>Last Name *</Text>
              <TextInput
                style={styles.input}
                placeholder="Enter last name"
                value={lastName}
                onChangeText={setLastName}
                placeholderTextColor="#999"
              />
            </View>
          </View>

          <View style={styles.inputContainer}>
            <Text style={styles.label}>Email *</Text>
            <View style={styles.emailHintContainer}>
              <TextInput
                style={styles.input}
                placeholder="name@company.com"
                value={email}
                onChangeText={handleEmailChange}
                keyboardType="email-address"
                autoCapitalize="none"
                placeholderTextColor="#999"
              />
              <Text style={styles.emailHint}>Must be valid email domain</Text>
            </View>
          </View>

          <View style={styles.inputContainer}>
            <Text style={styles.label}>Phone *</Text>
            <TextInput
              style={styles.input}
              placeholder="+919876543210"
              value={phone}
              onChangeText={setPhone}
              keyboardType="phone-pad"
              placeholderTextColor="#999"
            />
          </View>

          <View style={styles.inputContainer}>
            <View style={styles.labelRow}>
              <Text style={styles.label}>Password *</Text>
              {isPasswordManual && (
                <TouchableOpacity onPress={resetToAutoPassword}>
                  <Text style={styles.resetLink}>Reset to auto-generated</Text>
                </TouchableOpacity>
              )}
            </View>
            <View style={styles.passwordWrapper}>
              <TextInput
                style={styles.passwordInput}
                placeholder="Auto-generated from email"
                value={password}
                onChangeText={handlePasswordChange}
                secureTextEntry={!showPassword}
                placeholderTextColor="#999"
              />
              <TouchableOpacity
                onPress={() => setShowPassword(!showPassword)}
                style={styles.eyeIcon}
              >
                <MaterialIcons
                  name={showPassword ? 'visibility' : 'visibility-off'}
                  size={20}
                  color="#666"
                />
              </TouchableOpacity>
            </View>
            {!isPasswordManual && password && (
              <View style={styles.autoPasswordInfo}>
                <MaterialIcons name="info-outline" size={16} color="#4CAF50" />
                <Text style={styles.autoPasswordText}>
                  Auto-generated: {password} (You can edit if needed)
                </Text>
              </View>
            )}
          </View>

          <View style={styles.row}>
            <View style={styles.halfInput}>
              <Text style={styles.label}>Date of Birth *</Text>
              <TouchableOpacity
                style={styles.dateButton}
                onPress={() => setShowDOBPicker(true)}
              >
                <Text style={styles.dateButtonText}>
                  {formatDisplayDate(dateOfBirth)}
                </Text>
                <MaterialIcons name="calendar-today" size={20} color="#666" />
              </TouchableOpacity>
            </View>

            <View style={styles.halfInput}>
              <Text style={styles.label}>Gender *</Text>
              <View style={styles.genderContainer}>
                {genders.map(g => (
                  <TouchableOpacity
                    key={g}
                    style={[
                      styles.genderChip,
                      gender === g && styles.chipSelected,
                    ]}
                    onPress={() => setGender(g)}
                  >
                    <Text
                      style={[
                        styles.chipText,
                        gender === g && styles.chipTextSelected,
                      ]}
                    >
                      {g.charAt(0) + g.slice(1).toLowerCase()}
                    </Text>
                  </TouchableOpacity>
                ))}
              </View>
            </View>
          </View>

          {showDOBPicker && (
            <DateTimePicker
              value={dateOfBirth}
              mode="date"
              display="default"
              onChange={onDOBChange}
              maximumDate={new Date()}
            />
          )}
        </View>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Work Information</Text>

          <View style={styles.inputContainer}>
            <Text style={styles.label}>Employee Code *</Text>
            <TextInput
              style={styles.input}
              placeholder="EMP001"
              value={employeeCode}
              onChangeText={setEmployeeCode}
              autoCapitalize="characters"
              placeholderTextColor="#999"
            />
          </View>

          <View style={styles.row}>
            <View style={styles.halfInput}>
              <Text style={styles.label}>Department *</Text>
              <View style={styles.chipContainer}>
                {departments.map(dept => (
                  <TouchableOpacity
                    key={dept}
                    style={[
                      styles.chip,
                      department === dept && styles.chipSelected,
                    ]}
                    onPress={() => setDepartment(dept)}
                  >
                    <Text
                      style={[
                        styles.chipText,
                        department === dept && styles.chipTextSelected,
                      ]}
                    >
                      {dept}
                    </Text>
                  </TouchableOpacity>
                ))}
              </View>
            </View>

            <View style={styles.halfInput}>
              <Text style={styles.label}>Designation *</Text>
              <TextInput
                style={styles.input}
                placeholder="Senior Developer"
                value={designation}
                onChangeText={setDesignation}
                placeholderTextColor="#999"
              />
            </View>
          </View>

          <View style={styles.inputContainer}>
            <Text style={styles.label}>Date of Joining *</Text>
            <TouchableOpacity
              style={styles.dateButton}
              onPress={() => setShowDOJPicker(true)}
            >
              <Text style={styles.dateButtonText}>
                {formatDisplayDate(dateOfJoining)}
              </Text>
              <MaterialIcons name="calendar-today" size={20} color="#666" />
            </TouchableOpacity>
          </View>

          {showDOJPicker && (
            <DateTimePicker
              value={dateOfJoining}
              mode="date"
              display="default"
              onChange={onDOJChange}
            />
          )}

          <View style={styles.inputContainer}>
            <Text style={styles.label}>Base Salary *</Text>
            <TextInput
              style={styles.input}
              placeholder="50000"
              value={baseSalary}
              onChangeText={setBaseSalary}
              keyboardType="numeric"
              placeholderTextColor="#999"
            />
          </View>

          <View style={styles.inputContainer}>
            <Text style={styles.label}>Manager</Text>
            <TouchableOpacity
              style={styles.managerButton}
              onPress={() => setShowManagerModal(true)}
            >
              <Text style={styles.managerButtonText}>
                {selectedManager
                  ? `${selectedManager.firstName} ${selectedManager.lastName} (${selectedManager.employeeCode})`
                  : 'Select Manager (Optional)'}
              </Text>
              <MaterialIcons name="arrow-drop-down" size={24} color="#666" />
            </TouchableOpacity>
          </View>
        </View>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Address</Text>

          <View style={styles.inputContainer}>
            <Text style={styles.label}>Street</Text>
            <TextInput
              style={styles.input}
              placeholder="123 Main Street"
              value={street}
              onChangeText={setStreet}
              placeholderTextColor="#999"
            />
          </View>

          <View style={styles.row}>
            <View style={styles.halfInput}>
              <Text style={styles.label}>City</Text>
              <TextInput
                style={styles.input}
                placeholder="Ahmedabad"
                value={city}
                onChangeText={setCity}
                placeholderTextColor="#999"
              />
            </View>

            <View style={styles.halfInput}>
              <Text style={styles.label}>State</Text>
              <TextInput
                style={styles.input}
                placeholder="Gujarat"
                value={state}
                onChangeText={setState}
                placeholderTextColor="#999"
              />
            </View>
          </View>

          <View style={styles.row}>
            <View style={styles.halfInput}>
              <Text style={styles.label}>Pincode</Text>
              <TextInput
                style={styles.input}
                placeholder="380001"
                value={pincode}
                onChangeText={setPincode}
                keyboardType="numeric"
                placeholderTextColor="#999"
              />
            </View>

            <View style={styles.halfInput}>
              <Text style={styles.label}>Country</Text>
              <TextInput
                style={styles.input}
                placeholder="India"
                value={country}
                onChangeText={setCountry}
                placeholderTextColor="#999"
              />
            </View>
          </View>
        </View>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Emergency Contact *</Text>

          <View style={styles.inputContainer}>
            <Text style={styles.label}>Name *</Text>
            <TextInput
              style={styles.input}
              placeholder="Contact Name"
              value={emergencyName}
              onChangeText={setEmergencyName}
              placeholderTextColor="#999"
            />
          </View>

          <View style={styles.row}>
            <View style={styles.halfInput}>
              <Text style={styles.label}>Relationship</Text>
              <TextInput
                style={styles.input}
                placeholder="Father/Mother/Spouse"
                value={emergencyRelationship}
                onChangeText={setEmergencyRelationship}
                placeholderTextColor="#999"
              />
            </View>

            <View style={styles.halfInput}>
              <Text style={styles.label}>Phone *</Text>
              <TextInput
                style={styles.input}
                placeholder="+919876543210"
                value={emergencyPhone}
                onChangeText={setEmergencyPhone}
                keyboardType="phone-pad"
                placeholderTextColor="#999"
              />
            </View>
          </View>
        </View>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Roles & Permissions</Text>
          <View style={styles.chipContainer}>
            {availableRoles.map(role => (
              <TouchableOpacity
                key={role}
                style={[
                  styles.roleChip,
                  selectedRoles.includes(role) && styles.roleChipSelected,
                ]}
                onPress={() => toggleRole(role)}
              >
                <Text
                  style={[
                    styles.roleChipText,
                    selectedRoles.includes(role) && styles.roleChipTextSelected,
                  ]}
                >
                  {role}
                </Text>
                {selectedRoles.includes(role) && (
                  <MaterialIcons name="check" size={16} color="#fff" />
                )}
              </TouchableOpacity>
            ))}
          </View>
        </View>

        <TouchableOpacity
          style={[styles.submitButton, loading && styles.submitButtonDisabled]}
          onPress={handleSubmit}
          disabled={loading}
        >
          {loading ? (
            <ActivityIndicator color="#fff" />
          ) : (
            <Text style={styles.submitButtonText}>Create Employee</Text>
          )}
        </TouchableOpacity>

        <View style={styles.bottomSpace} />
      </ScrollView>

      <Modal
        visible={showManagerModal}
        transparent={true}
        animationType="slide"
        onRequestClose={() => setShowManagerModal(false)}
      >
        <View style={styles.modalOverlay}>
          <View style={styles.managerModalContent}>
            <View style={styles.modalHeader}>
              <Text style={styles.modalHeaderTitle}>Select Manager</Text>
              <TouchableOpacity onPress={() => setShowManagerModal(false)}>
                <MaterialIcons name="close" size={24} color="#333" />
              </TouchableOpacity>
            </View>

            <ScrollView style={styles.managerList}>
              <TouchableOpacity
                style={styles.managerItem}
                onPress={() => {
                  setSelectedManager(null);
                  setShowManagerModal(false);
                }}
              >
                <Text style={styles.managerItemText}>No Manager</Text>
              </TouchableOpacity>

              {managers.map(manager => (
                <TouchableOpacity
                  key={manager.id}
                  style={[
                    styles.managerItem,
                    selectedManager?.id === manager.id &&
                      styles.managerItemSelected,
                  ]}
                  onPress={() => {
                    setSelectedManager(manager);
                    setShowManagerModal(false);
                  }}
                >
                  <View style={styles.managerInfo}>
                    <Text style={styles.managerName}>
                      {manager.firstName} {manager.lastName}
                    </Text>
                    <Text style={styles.managerDetails}>
                      {manager.employeeCode} • {manager.phone}
                    </Text>
                  </View>
                  {selectedManager?.id === manager.id && (
                    <MaterialIcons name="check" size={24} color="#007AFF" />
                  )}
                </TouchableOpacity>
              ))}
            </ScrollView>
          </View>
        </View>
      </Modal>

      <Modal
        visible={showSuccessModal}
        transparent={true}
        animationType="fade"
        onRequestClose={handleModalClose}
      >
        <View style={styles.modalOverlay}>
          <View style={styles.modalContent}>
            <View style={styles.successIcon}>
              <MaterialIcons name="check" size={40} color="#fff" />
            </View>

            <Text style={styles.modalTitle}>Employee Created!</Text>
            <Text style={styles.modalSubtitle}>
              New employee has been added successfully
            </Text>

            {createdEmployee && (
              <View style={styles.modalDetails}>
                <View style={styles.modalDetailRow}>
                  <Text style={styles.modalDetailLabel}>Name:</Text>
                  <Text style={styles.modalDetailValue}>
                    {createdEmployee.firstName} {createdEmployee.lastName}
                  </Text>
                </View>

                <View style={styles.modalDetailRow}>
                  <Text style={styles.modalDetailLabel}>Email:</Text>
                  <Text style={styles.modalDetailValue}>
                    {createdEmployee.email}
                  </Text>
                </View>

                <View style={styles.modalDetailRow}>
                  <Text style={styles.modalDetailLabel}>Employee Code:</Text>
                  <Text style={styles.modalDetailValue}>
                    {createdEmployee.employeeCode}
                  </Text>
                </View>

                <View style={styles.modalDetailRow}>
                  <Text style={styles.modalDetailLabel}>Department:</Text>
                  <Text style={styles.modalDetailValue}>
                    {createdEmployee.department}
                  </Text>
                </View>

                <View style={styles.modalDetailRow}>
                  <Text style={styles.modalDetailLabel}>Designation:</Text>
                  <Text style={styles.modalDetailValue}>
                    {createdEmployee.designation}
                  </Text>
                </View>

                <View style={styles.modalDetailRow}>
                  <Text style={styles.modalDetailLabel}>Salary:</Text>
                  <Text style={styles.modalDetailValue}>
                    {formatSalary(createdEmployee.baseSalary)}
                  </Text>
                </View>
              </View>
            )}

            <TouchableOpacity
              style={styles.modalButton}
              onPress={handleModalClose}
            >
              <Text style={styles.modalButtonText}>Done</Text>
            </TouchableOpacity>
          </View>
        </View>
      </Modal>
    </View>
  );
};

export default AddEmployeeScreen;

// ... (Keep all your existing imports and logic)

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F5F5F5',
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 16,
    backgroundColor: '#fff',
    borderBottomWidth: 1,
    borderBottomColor: '#E0E0E0',
  },
  headerTitle: {
    fontSize: 20,
    fontWeight: '600',
    color: '#333',
  },
  scrollView: {
    flex: 1,
  },
  section: {
    paddingHorizontal: 16,
    marginTop: 24,
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 16,
  },
  row: {
    flexDirection: 'row',
    gap: 12,
  },
  halfInput: {
    flex: 1,
    marginBottom: 16,
  },
  inputContainer: {
    marginBottom: 16,
  },
  label: {
    fontSize: 14,
    fontWeight: '500',
    color: '#333',
    marginBottom: 8,
  },
  labelRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8,
  },
  input: {
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 12,
    fontSize: 16,
    color: '#333',
  },
  passwordWrapper: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    borderRadius: 8,
  },
  passwordInput: {
    flex: 1,
    paddingHorizontal: 12,
    paddingVertical: 12,
    fontSize: 16,
    color: '#333',
  },
  eyeIcon: {
    padding: 12,
  },
  resetLink: {
    fontSize: 12,
    color: '#007AFF',
    fontWeight: '500',
  },
  autoPasswordInfo: {
    flexDirection: 'row',
    alignItems: 'center',
    marginTop: 8,
    backgroundColor: '#E8F5E9',
    padding: 8,
    borderRadius: 6,
    gap: 6,
  },
  autoPasswordText: {
    fontSize: 12,
    color: '#2E7D32',
    flex: 1,
  },
  dateButton: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 12,
  },
  dateButtonText: {
    fontSize: 16,
    color: '#333',
  },
  // Gender Chips
  genderContainer: {
    flexDirection: 'row',
    gap: 8,
  },
  genderChip: {
    flex: 1,
    paddingVertical: 12,
    borderRadius: 8,
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    alignItems: 'center',
  },
  // Multi-select Chips (Dept/Roles)
  chipContainer: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
  },
  chip: {
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 20,
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
  },
  chipSelected: {
    backgroundColor: '#007AFF',
    borderColor: '#007AFF',
  },
  chipText: {
    fontSize: 14,
    color: '#666',
  },
  chipTextSelected: {
    color: '#fff',
    fontWeight: '500',
  },
  roleChip: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 20,
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    gap: 6,
  },
  roleChipSelected: {
    backgroundColor: '#4CAF50',
    borderColor: '#4CAF50',
  },
  roleChipText: {
    fontSize: 14,
    color: '#666',
  },
  roleChipTextSelected: {
    color: '#fff',
    fontWeight: '500',
  },
  // Manager Styles
  managerButton: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 12,
  },
  managerButtonText: {
    fontSize: 15,
    color: '#333',
    flex: 1,
  },
  managerModalContent: {
    backgroundColor: '#fff',
    borderTopLeftRadius: 20,
    borderTopRightRadius: 20,
    paddingTop: 20,
    maxHeight: '80%',
    width: '100%',
    position: 'absolute',
    bottom: 0,
  },
  modalHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 20,
    paddingBottom: 20,
    borderBottomWidth: 1,
    borderBottomColor: '#EEE',
  },
  modalHeaderTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#333',
  },
  managerList: {
    padding: 16,
  },
  managerItem: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 16,
    paddingHorizontal: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#F0F0F0',
  },
  managerItemSelected: {
    backgroundColor: '#F0F7FF',
  },
  managerInfo: {
    flex: 1,
  },
  managerName: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
  },
  managerDetails: {
    fontSize: 12,
    color: '#666',
    marginTop: 2,
  },
  // Form Submission
  submitButton: {
    backgroundColor: '#007AFF',
    paddingVertical: 16,
    borderRadius: 8,
    alignItems: 'center',
    marginHorizontal: 16,
    marginTop: 32,
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
  },
  submitButtonDisabled: {
    backgroundColor: '#B0B0B0',
  },
  submitButtonText: {
    fontSize: 16,
    fontWeight: '600',
    color: '#fff',
  },
  bottomSpace: {
    height: 40,
  },
  // Success Modal
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  modalContent: {
    backgroundColor: '#fff',
    borderRadius: 16,
    padding: 24,
    width: '90%',
    alignItems: 'center',
  },
  successIcon: {
    width: 60,
    height: 60,
    borderRadius: 30,
    backgroundColor: '#4CAF50',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 16,
  },
  modalTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#333',
    marginBottom: 8,
  },
  modalSubtitle: {
    fontSize: 14,
    color: '#666',
    textAlign: 'center',
    marginBottom: 20,
  },
  modalDetails: {
    width: '100%',
    backgroundColor: '#F9F9F9',
    padding: 16,
    borderRadius: 12,
    marginBottom: 20,
  },
  modalDetailRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginBottom: 8,
  },
  modalDetailLabel: {
    color: '#666',
    fontSize: 13,
  },
  modalDetailValue: {
    fontWeight: '600',
    color: '#333',
    fontSize: 13,
  },
  modalButton: {
    backgroundColor: '#007AFF',
    paddingVertical: 12,
    paddingHorizontal: 40,
    borderRadius: 8,
  },
  modalButtonText: {
    color: '#fff',
    fontWeight: '600',
    fontSize: 16,
  },
});
