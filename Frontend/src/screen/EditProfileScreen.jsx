import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TextInput,
  TouchableOpacity,
  ActivityIndicator,
  Alert,
  Platform,
} from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import DateTimePicker from '@react-native-community/datetimepicker';
import { editMyProfile } from '../api/api';

const EditProfileScreen = ({ navigation, route }) => {
  const { profile } = route.params;

  const [loading, setLoading] = useState(false);
  const [showDatePicker, setShowDatePicker] = useState(false);

  const stripCountryCode = phone =>
    phone?.startsWith('+91') ? phone.substring(3) : phone;

  // Form state
  const [formData, setFormData] = useState({
    firstName: profile.firstName || '',
    lastName: profile.lastName || '',
    phone: stripCountryCode(profile.phone) || '',
    profilePhoto: profile.profilePhoto || '',
    dateOfBirth: profile.dateOfBirth ? new Date(profile.dateOfBirth) : null,
    address: {
      street: profile.address?.street || '',
      city: profile.address?.city || '',
      state: profile.address?.state || '',
      pincode: profile.address?.pincode || '',
      country: profile.address?.country || '',
    },
    emergencyContacts: profile.emergencyContact || [],
  });

  const normalizePhone = phone => {
    if (!phone) return null;

    let cleaned = phone.replace(/\s+/g, '').replace(/-/g, '');

    // Remove leading +
    if (cleaned.startsWith('+')) {
      cleaned = cleaned.substring(1);
    }

    // Remove leading 91 if present
    if (cleaned.startsWith('91') && cleaned.length === 12) {
      cleaned = cleaned.substring(2);
    }

    // Must be exactly 10 digits now
    if (!/^\d{10}$/.test(cleaned)) {
      throw new Error('Invalid Indian phone number');
    }

    return `+91${cleaned}`;
  };

  const [errors, setErrors] = useState({});

  const buildPatchPayload = () => {
    const payload = {};

    if (formData.firstName !== profile.firstName) {
      payload.firstName = formData.firstName.trim();
    }

    if (formData.lastName !== profile.lastName) {
      payload.lastName = formData.lastName.trim();
    }

    if (formData.phone !== profile.phone) {
      let cleanPhone;
      try {
        cleanPhone = normalizePhone(formData.phone);
      } catch (error) {
        Alert.alert('Validation Error', error.message);
        return null; // stop PATCH
      }
      payload.phone = cleanPhone;
    }

    if (formData.profilePhoto !== profile.profilePhoto) {
      payload.profilePhoto = formData.profilePhoto.trim();
    }

    const dob = formData.dateOfBirth?.toISOString().split('T')[0] || null;

    if (dob !== profile.dateOfBirth) {
      payload.dateOfBirth = dob;
    }

    // Address
    if (JSON.stringify(formData.address) !== JSON.stringify(profile.address)) {
      payload.address = {
        street: formData.address.street.trim(),
        city: formData.address.city.trim(),
        state: formData.address.state.trim(),
        pincode: formData.address.pincode.trim(),
        country: formData.address.country.trim(),
      };
    }

    // Emergency contacts
    if (
      JSON.stringify(formData.emergencyContacts) !==
      JSON.stringify(profile.emergencyContacts)
    ) {
      payload.emergencyContacts = formData.emergencyContacts.map(c => ({
        name: c.name.trim(),
        phone: normalizePhone(c.phone),
        relationship: c.relationship.trim(),
      }));
    }

    return payload;
  };

  const validateForm = () => {
    const newErrors = {};

    if (!formData.firstName.trim()) {
      newErrors.firstName = 'First name is required';
    }

    if (!formData.lastName.trim()) {
      newErrors.lastName = 'Last name is required';
    }

    if (formData.phone && !/^\d{10}$/.test(formData.phone.replace(/\s/g, ''))) {
      newErrors.phone = 'Please enter a valid 10-digit phone number';
    }

    // Validate emergency contacts
    formData.emergencyContacts.forEach((contact, index) => {
      if (!contact.name.trim()) {
        newErrors[`emergency_name_${index}`] = 'Name is required';
      }
      if (!contact.phone.trim()) {
        newErrors[`emergency_phone_${index}`] = 'Phone is required';
      } else {
        try {
          normalizePhone(contact.phone);
        } catch (error) {
          newErrors[`emergency_phone_${index}`] = 'Invalid Phone number';
        }
      }
      if (!contact.relationship.trim()) {
        newErrors[`emergency_relationship_${index}`] =
          'Relationship is required';
      }
    });

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async () => {
    if (!validateForm()) {
      Alert.alert('Validation Error', 'Please fix the errors in the form');
      return;
    }

    try {
      setLoading(true);

      // Format data for API
      const payload = buildPatchPayload();

      if (Object.keys(payload).length === 0) {
        Alert.alert('No Changes', 'You have not modified any fields');
        return;
      }

      const response = await editMyProfile(payload);

      Alert.alert('Success', 'Profile updated successfully', [
        {
          text: 'OK',
          onPress: () => navigation.goBack(),
        },
      ]);
    } catch (error) {
      console.error('Error updating profile:', error.message);
      Alert.alert('Error', error.message || 'Failed to update profile');
    } finally {
      setLoading(false);
    }
  };

  const handleDateChange = (event, selectedDate) => {
    setShowDatePicker(Platform.OS === 'ios');
    if (selectedDate) {
      setFormData({ ...formData, dateOfBirth: selectedDate });
    }
  };

  const addEmergencyContact = () => {
    setFormData({
      ...formData,
      emergencyContacts: [
        ...formData.emergencyContacts,
        { name: '', phone: '', relationship: '' },
      ],
    });
  };

  const removeEmergencyContact = index => {
    Alert.alert(
      'Remove Contact',
      'Are you sure you want to remove this emergency contact?',
      [
        { text: 'Cancel', style: 'cancel' },
        {
          text: 'Remove',
          style: 'destructive',
          onPress: () => {
            const updatedContacts = formData.emergencyContacts.filter(
              (_, i) => i !== index,
            );
            setFormData({ ...formData, emergencyContacts: updatedContacts });
          },
        },
      ],
    );
  };

  const updateEmergencyContact = (index, field, value) => {
    const updatedContacts = [...formData.emergencyContacts];
    updatedContacts[index][field] = value;
    setFormData({ ...formData, emergencyContacts: updatedContacts });
  };

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity onPress={() => navigation.goBack()}>
          <MaterialIcons name="arrow-back" size={24} color="#333" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Edit Profile</Text>
        <View style={{ width: 24 }} />
      </View>

      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
      >
        {/* Personal Information */}
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Personal Information</Text>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>
              First Name <Text style={styles.required}>*</Text>
            </Text>
            <TextInput
              style={[styles.input, errors.firstName && styles.inputError]}
              value={formData.firstName}
              onChangeText={text =>
                setFormData({ ...formData, firstName: text })
              }
              placeholder="Enter first name"
              placeholderTextColor="#999"
            />
            {errors.firstName && (
              <Text style={styles.errorText}>{errors.firstName}</Text>
            )}
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>
              Last Name <Text style={styles.required}>*</Text>
            </Text>
            <TextInput
              style={[styles.input, errors.lastName && styles.inputError]}
              value={formData.lastName}
              onChangeText={text =>
                setFormData({ ...formData, lastName: text })
              }
              placeholder="Enter last name"
              placeholderTextColor="#999"
            />
            {errors.lastName && (
              <Text style={styles.errorText}>{errors.lastName}</Text>
            )}
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>Phone</Text>
            <TextInput
              style={[styles.input, errors.phone && styles.inputError]}
              value={formData.phone}
              onChangeText={text => {
                const digitsOnly = text.replace(/\D/g, '');
                setFormData({ ...formData, phone: digitsOnly });
              }}
              keyboardType="phone-pad"
              placeholder="Enter phone number"
              placeholderTextColor="#999"
              maxLength={10}
            />
            {errors.phone && (
              <Text style={styles.errorText}>{errors.phone}</Text>
            )}
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>Profile Photo URL</Text>
            <TextInput
              style={styles.input}
              value={formData.profilePhoto}
              onChangeText={text =>
                setFormData({ ...formData, profilePhoto: text })
              }
              placeholder="Enter profile photo URL"
              placeholderTextColor="#999"
              autoCapitalize="none"
            />
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>Date of Birth</Text>
            <TouchableOpacity
              style={styles.dateInput}
              onPress={() => setShowDatePicker(true)}
            >
              <Text
                style={
                  formData.dateOfBirth
                    ? styles.dateText
                    : styles.datePlaceholder
                }
              >
                {formData.dateOfBirth
                  ? formData.dateOfBirth.toLocaleDateString('en-IN', {
                      day: '2-digit',
                      month: 'short',
                      year: 'numeric',
                    })
                  : 'Select date of birth'}
              </Text>
              <MaterialIcons name="calendar-today" size={20} color="#666" />
            </TouchableOpacity>
          </View>

          {showDatePicker && (
            <DateTimePicker
              value={formData.dateOfBirth || new Date()}
              mode="date"
              display={Platform.OS === 'ios' ? 'spinner' : 'default'}
              onChange={handleDateChange}
              maximumDate={new Date()}
            />
          )}
        </View>

        {/* Address */}
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Address</Text>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>Street</Text>
            <TextInput
              style={styles.input}
              value={formData.address.street}
              onChangeText={text =>
                setFormData({
                  ...formData,
                  address: { ...formData.address, street: text },
                })
              }
              placeholder="Enter street address"
              placeholderTextColor="#999"
            />
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>City</Text>
            <TextInput
              style={styles.input}
              value={formData.address.city}
              onChangeText={text =>
                setFormData({
                  ...formData,
                  address: { ...formData.address, city: text },
                })
              }
              placeholder="Enter city"
              placeholderTextColor="#999"
            />
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>State</Text>
            <TextInput
              style={styles.input}
              value={formData.address.state}
              onChangeText={text =>
                setFormData({
                  ...formData,
                  address: { ...formData.address, state: text },
                })
              }
              placeholder="Enter state"
              placeholderTextColor="#999"
            />
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>Pincode</Text>
            <TextInput
              style={styles.input}
              value={formData.address.pincode}
              onChangeText={text =>
                setFormData({
                  ...formData,
                  address: { ...formData.address, pincode: text },
                })
              }
              placeholder="Enter pincode"
              placeholderTextColor="#999"
              keyboardType="numeric"
              maxLength={6}
            />
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.label}>Country</Text>
            <TextInput
              style={styles.input}
              value={formData.address.country}
              onChangeText={text =>
                setFormData({
                  ...formData,
                  address: { ...formData.address, country: text },
                })
              }
              placeholder="Enter country"
              placeholderTextColor="#999"
            />
          </View>
        </View>

        {/* Emergency Contacts */}
        <View style={styles.section}>
          <View style={styles.sectionHeader}>
            <Text style={styles.sectionTitle}>Emergency Contacts</Text>
            <TouchableOpacity
              style={styles.addButton}
              onPress={addEmergencyContact}
            >
              <MaterialIcons name="add" size={20} color="#007AFF" />
              <Text style={styles.addButtonText}>Add</Text>
            </TouchableOpacity>
          </View>

          {formData.emergencyContacts.map((contact, index) => (
            <View key={index} style={styles.emergencyContactCard}>
              <View style={styles.contactHeader}>
                <Text style={styles.contactTitle}>Contact {index + 1}</Text>
                <TouchableOpacity onPress={() => removeEmergencyContact(index)}>
                  <MaterialIcons name="delete" size={20} color="#F44336" />
                </TouchableOpacity>
              </View>

              <View style={styles.inputGroup}>
                <Text style={styles.label}>
                  Name <Text style={styles.required}>*</Text>
                </Text>
                <TextInput
                  style={[
                    styles.input,
                    errors[`emergency_name_${index}`] && styles.inputError,
                  ]}
                  value={contact.name}
                  onChangeText={text =>
                    updateEmergencyContact(index, 'name', text)
                  }
                  placeholder="Enter name"
                  placeholderTextColor="#999"
                />
                {errors[`emergency_name_${index}`] && (
                  <Text style={styles.errorText}>
                    {errors[`emergency_name_${index}`]}
                  </Text>
                )}
              </View>

              <View style={styles.inputGroup}>
                <Text style={styles.label}>
                  Phone <Text style={styles.required}>*</Text>
                </Text>
                <TextInput
                  style={[
                    styles.input,
                    errors[`emergency_phone_${index}`] && styles.inputError,
                  ]}
                  value={contact.phone}
                  onChangeText={text =>
                    updateEmergencyContact(index, 'phone', text)
                  }
                  placeholder="Enter phone number"
                  placeholderTextColor="#999"
                  keyboardType="phone-pad"
                  maxLength={10}
                />
                {errors[`emergency_phone_${index}`] && (
                  <Text style={styles.errorText}>
                    {errors[`emergency_phone_${index}`]}
                  </Text>
                )}
              </View>

              <View style={styles.inputGroup}>
                <Text style={styles.label}>
                  Relationship <Text style={styles.required}>*</Text>
                </Text>
                <TextInput
                  style={[
                    styles.input,
                    errors[`emergency_relationship_${index}`] &&
                      styles.inputError,
                  ]}
                  value={contact.relationship}
                  onChangeText={text =>
                    updateEmergencyContact(index, 'relationship', text)
                  }
                  placeholder="Enter relationship"
                  placeholderTextColor="#999"
                />
                {errors[`emergency_relationship_${index}`] && (
                  <Text style={styles.errorText}>
                    {errors[`emergency_relationship_${index}`]}
                  </Text>
                )}
              </View>
            </View>
          ))}

          {formData.emergencyContacts.length === 0 && (
            <View style={styles.emptyState}>
              <MaterialIcons name="person-add" size={48} color="#CCC" />
              <Text style={styles.emptyText}>No emergency contacts added</Text>
              <Text style={styles.emptySubtext}>
                Tap the Add button to add an emergency contact
              </Text>
            </View>
          )}
        </View>

        <View style={styles.bottomSpace} />
      </ScrollView>

      {/* Save Button */}
      <View style={styles.footer}>
        <TouchableOpacity
          style={[styles.saveButton, loading && styles.saveButtonDisabled]}
          onPress={handleSubmit}
          disabled={loading}
        >
          {loading ? (
            <ActivityIndicator color="#fff" />
          ) : (
            <Text style={styles.saveButtonText}>Save Changes</Text>
          )}
        </TouchableOpacity>
      </View>
    </View>
  );
};

export default EditProfileScreen;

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
  headerTitle: {
    fontSize: 20,
    fontWeight: '600',
    color: '#333',
  },
  scrollView: {
    flex: 1,
  },
  section: {
    marginTop: 16,
    paddingHorizontal: 16,
  },
  sectionHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 12,
  },
  inputGroup: {
    marginBottom: 16,
  },
  label: {
    fontSize: 14,
    fontWeight: '500',
    color: '#333',
    marginBottom: 8,
  },
  required: {
    color: '#F44336',
  },
  input: {
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    borderRadius: 8,
    paddingHorizontal: 16,
    paddingVertical: 12,
    fontSize: 16,
    color: '#333',
  },
  inputError: {
    borderColor: '#F44336',
  },
  errorText: {
    fontSize: 12,
    color: '#F44336',
    marginTop: 4,
  },
  dateInput: {
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    borderRadius: 8,
    paddingHorizontal: 16,
    paddingVertical: 12,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  dateText: {
    fontSize: 16,
    color: '#333',
  },
  datePlaceholder: {
    fontSize: 16,
    color: '#999',
  },
  addButton: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#E3F2FD',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 8,
  },
  addButtonText: {
    fontSize: 14,
    fontWeight: '600',
    color: '#007AFF',
    marginLeft: 4,
  },
  emergencyContactCard: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
    borderWidth: 1,
    borderColor: '#E0E0E0',
  },
  contactHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 16,
  },
  contactTitle: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
  },
  emptyState: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 32,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#E0E0E0',
    borderStyle: 'dashed',
  },
  emptyText: {
    fontSize: 16,
    fontWeight: '500',
    color: '#666',
    marginTop: 16,
  },
  emptySubtext: {
    fontSize: 14,
    color: '#999',
    marginTop: 4,
    textAlign: 'center',
  },
  footer: {
    backgroundColor: '#fff',
    paddingHorizontal: 16,
    paddingVertical: 12,
    borderTopWidth: 1,
    borderTopColor: '#E0E0E0',
  },
  saveButton: {
    backgroundColor: '#007AFF',
    paddingVertical: 16,
    borderRadius: 8,
    alignItems: 'center',
  },
  saveButtonDisabled: {
    backgroundColor: '#B3D9FF',
  },
  saveButtonText: {
    fontSize: 16,
    fontWeight: '600',
    color: '#fff',
  },
  bottomSpace: {
    height: 32,
  },
});
