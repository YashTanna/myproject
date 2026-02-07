import React, { useEffect, useState } from 'react';
import {
  StyleSheet,
  View,
  Text,
  ScrollView,
  TouchableOpacity,
  Image,
  ActivityIndicator,
  Linking,
} from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import { getEmployeeDetailById } from '../../api/api';
import { useFocusEffect } from '@react-navigation/native';

const EmployeeDetailScreen = ({ navigation, route }) => {
  const { employeeId } = route.params;

  const [employee, setEmployee] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchEmployeeDetails();
  }, []);

  const fetchEmployeeDetails = async () => {
    try {
      const data = await getEmployeeDetailById(employeeId);
      setEmployee(data);
    } catch (error) {
      console.error('Error fetching employee details:', error);
    } finally {
      setLoading(false);
    }
  };

  const getInitials = () => {
    return `${employee.firstName.charAt(0)}${employee.lastName.charAt(0)}`;
  };

  const formatSalary = salary => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0,
    }).format(salary);
  };

  const formatDate = dateString => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    });
  };

  const formatAddress = address => {
    if (!address) return '';
    return `${address.street}, ${address.city}, ${address.state} - ${address.pincode}, ${address.country}`;
  };

  const handlePhoneCall = phoneNumber => {
    if (phoneNumber) {
      Linking.openURL(`tel:${phoneNumber}`);
    }
  };

  // ✅ REQUIRED GUARD (no UI change)
  if (loading || !employee) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#007AFF" />
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity onPress={() => navigation.goBack()}>
          <MaterialIcons name="arrow-back" size={24} color="#333" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Employee Details</Text>
        {/* <TouchableOpacity>
          <MaterialIcons name="edit" size={24} color="#007AFF" />
        </TouchableOpacity> */}
        <View></View>
      </View>

      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.profileHeader}>
          {employee.profilePhoto ? (
            <Image
              source={{ uri: employee.profilePhoto }}
              style={styles.detailAvatar}
            />
          ) : (
            <View style={styles.detailAvatarPlaceholder}>
              <Text style={styles.detailAvatarText}>{getInitials()}</Text>
            </View>
          )}

          <Text style={styles.detailName}>
            {employee.firstName} {employee.lastName}
          </Text>

          {employee.designation && (
            <Text style={styles.designation}>{employee.designation}</Text>
          )}

          <Text style={styles.detailEmployeeCode}>{employee.employeeCode}</Text>

          <View style={styles.rolesContainer}>
            {employee.role.map((role, index) => (
              <View key={index} style={styles.detailRoleBadge}>
                <Text style={styles.detailRoleText}>{role}</Text>
              </View>
            ))}
          </View>
        </View>

        {/* Personal Information */}
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Personal Information</Text>

          <View style={styles.infoCard}>
            <View style={styles.infoRow}>
              <View style={styles.infoIcon}>
                <MaterialIcons name="person" size={20} color="#007AFF" />
              </View>
              <View style={styles.infoContent}>
                <Text style={styles.infoLabel}>Full Name</Text>
                <Text style={styles.infoValue}>
                  {employee.firstName} {employee.lastName}
                </Text>
              </View>
            </View>

            <View style={styles.divider} />

            <View style={styles.infoRow}>
              <View style={styles.infoIcon}>
                <MaterialIcons name="email" size={20} color="#007AFF" />
              </View>
              <View style={styles.infoContent}>
                <Text style={styles.infoLabel}>Email</Text>
                <Text style={styles.infoValue}>{employee.email}</Text>
              </View>
            </View>

            {employee.phone && (
              <>
                <View style={styles.divider} />
                <TouchableOpacity
                  style={styles.infoRow}
                  onPress={() => handlePhoneCall(employee.phone)}
                >
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="phone" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Phone</Text>
                    <Text style={[styles.infoValue, styles.phoneNumber]}>
                      {employee.phone}
                    </Text>
                  </View>
                  <MaterialIcons name="call" size={20} color="#007AFF" />
                </TouchableOpacity>
              </>
            )}

            {employee.dateOfBirth && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="cake" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Date of Birth</Text>
                    <Text style={styles.infoValue}>
                      {formatDate(employee.dateOfBirth)}
                    </Text>
                  </View>
                </View>
              </>
            )}

            {employee.gender && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="wc" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Gender</Text>
                    <Text style={styles.infoValue}>
                      {employee.gender.charAt(0) +
                        employee.gender.slice(1).toLowerCase()}
                    </Text>
                  </View>
                </View>
              </>
            )}

            {employee.address && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons
                      name="location-on"
                      size={20}
                      color="#007AFF"
                    />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Address</Text>
                    <Text style={styles.infoValue}>
                      {formatAddress(employee.address)}
                    </Text>
                  </View>
                </View>
              </>
            )}
          </View>
        </View>

        {/* Work Information */}
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Work Information</Text>

          <View style={styles.infoCard}>
            <View style={styles.infoRow}>
              <View style={styles.infoIcon}>
                <MaterialIcons name="badge" size={20} color="#007AFF" />
              </View>
              <View style={styles.infoContent}>
                <Text style={styles.infoLabel}>Employee Code</Text>
                <Text style={styles.infoValue}>{employee.employeeCode}</Text>
              </View>
            </View>

            <View style={styles.divider} />

            <View style={styles.infoRow}>
              <View style={styles.infoIcon}>
                <MaterialIcons name="business" size={20} color="#007AFF" />
              </View>
              <View style={styles.infoContent}>
                <Text style={styles.infoLabel}>Department</Text>
                <Text style={styles.infoValue}>{employee.department}</Text>
              </View>
            </View>

            {employee.designation && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="work" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Designation</Text>
                    <Text style={styles.infoValue}>{employee.designation}</Text>
                  </View>
                </View>
              </>
            )}

            {employee.dateOfJoining && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="event" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Date of Joining</Text>
                    <Text style={styles.infoValue}>
                      {formatDate(employee.dateOfJoining)}
                    </Text>
                  </View>
                </View>
              </>
            )}

            <View style={styles.divider} />

            <View style={styles.infoRow}>
              <View style={styles.infoIcon}>
                <MaterialIcons
                  name="account-balance-wallet"
                  size={20}
                  color="#007AFF"
                />
              </View>
              <View style={styles.infoContent}>
                <Text style={styles.infoLabel}>Base Salary</Text>
                <Text style={styles.infoValue}>
                  {formatSalary(employee.baseSalary)}
                </Text>
              </View>
            </View>
          </View>
        </View>
        {/* Manager Information */}
        {employee.managerDto && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Manager</Text>

            <TouchableOpacity
              style={styles.infoCard}
              onPress={() =>
                navigation.push('EmployeeDetail', {
                  employeeId: employee.managerDto.id,
                })
              }
            >
              <View style={styles.infoRow}>
                <View style={styles.infoIcon}>
                  <MaterialIcons name="person" size={20} color="#007AFF" />
                </View>
                <View style={styles.infoContent}>
                  <Text style={styles.infoLabel}>Name</Text>
                  <Text style={styles.infoValue}>
                    {employee.managerDto.firstName}{' '}
                    {employee.managerDto.lastName}
                  </Text>
                </View>
                <MaterialIcons name="chevron-right" size={24} color="#C7C7CC" />
              </View>

              <View style={styles.divider} />

              <View style={styles.infoRow}>
                <View style={styles.infoIcon}>
                  <MaterialIcons name="badge" size={20} color="#007AFF" />
                </View>
                <View style={styles.infoContent}>
                  <Text style={styles.infoLabel}>Employee Code</Text>
                  <Text style={styles.infoValue}>
                    {employee.managerDto.employeeCode}
                  </Text>
                </View>
              </View>

              {employee.managerDto.phone && (
                <>
                  <View style={styles.divider} />
                  <View style={styles.infoRow}>
                    <View style={styles.infoIcon}>
                      <MaterialIcons name="phone" size={20} color="#007AFF" />
                    </View>
                    <View style={styles.infoContent}>
                      <Text style={styles.infoLabel}>Phone</Text>
                      <Text style={[styles.infoValue, styles.phoneNumber]}>
                        {employee.managerDto.phone}
                      </Text>
                    </View>
                  </View>
                </>
              )}
            </TouchableOpacity>
          </View>
        )}

        {/* Subordinates */}
        {employee.subordinates && employee.subordinates.length > 0 && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Team</Text>

            <TouchableOpacity
              style={styles.infoCard}
              onPress={() =>
                navigation.navigate('SubordinatesList', {
                  subordinates: employee.subordinates,
                  managerName: `${employee.firstName} ${employee.lastName}`,
                })
              }
            >
              <View style={styles.infoRow}>
                <View style={styles.infoIcon}>
                  <MaterialIcons name="people" size={20} color="#007AFF" />
                </View>
                <View style={styles.infoContent}>
                  <Text style={styles.infoLabel}>Subordinates</Text>
                  <Text style={styles.infoValue}>
                    {employee.subordinates.length}{' '}
                    {employee.subordinates.length === 1 ? 'member' : 'members'}
                  </Text>
                </View>
                <MaterialIcons name="chevron-right" size={24} color="#C7C7CC" />
              </View>
            </TouchableOpacity>
          </View>
        )}

        {/* Emergency Contacts */}
        {employee.emergencyContact && employee.emergencyContact.length > 0 && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Emergency Contact</Text>

            {employee.emergencyContact.map((contact, index) => (
              <View
                key={index}
                style={[styles.infoCard, index > 0 && styles.cardSpacing]}
              >
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="person" size={20} color="#FF5722" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Name</Text>
                    <Text style={styles.infoValue}>{contact.name}</Text>
                  </View>
                </View>

                <View style={styles.divider} />

                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="people" size={20} color="#FF5722" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Relationship</Text>
                    <Text style={styles.infoValue}>{contact.relationship}</Text>
                  </View>
                </View>

                <View style={styles.divider} />

                <TouchableOpacity
                  style={styles.infoRow}
                  onPress={() => handlePhoneCall(contact.phone)}
                >
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="phone" size={20} color="#FF5722" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Phone</Text>
                    <Text style={[styles.infoValue, styles.phoneNumber]}>
                      {contact.phone}
                    </Text>
                  </View>
                  <MaterialIcons name="call" size={20} color="#FF5722" />
                </TouchableOpacity>
              </View>
            ))}
          </View>
        )}

        <View style={styles.bottomSpace} />
      </ScrollView>
    </View>
  );
};

export default EmployeeDetailScreen;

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
  profileHeader: {
    backgroundColor: '#fff',
    paddingVertical: 32,
    paddingHorizontal: 16,
    alignItems: 'center',
    borderBottomWidth: 1,
    borderBottomColor: '#E0E0E0',
  },
  detailAvatar: {
    width: 100,
    height: 100,
    borderRadius: 50,
  },
  detailAvatarPlaceholder: {
    width: 100,
    height: 100,
    borderRadius: 50,
    backgroundColor: '#007AFF',
    justifyContent: 'center',
    alignItems: 'center',
  },
  detailAvatarText: {
    fontSize: 36,
    fontWeight: 'bold',
    color: '#fff',
  },
  detailName: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#333',
    marginTop: 16,
    marginBottom: 4,
  },
  designation: {
    fontSize: 16,
    color: '#666',
    marginBottom: 4,
  },
  detailEmployeeCode: {
    fontSize: 14,
    color: '#999',
    marginBottom: 16,
  },
  rolesContainer: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'center',
    gap: 8,
  },
  detailRoleBadge: {
    backgroundColor: '#E3F2FD',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
  },
  detailRoleText: {
    fontSize: 12,
    fontWeight: '600',
    color: '#007AFF',
  },
  section: {
    marginTop: 16,
    paddingHorizontal: 16,
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 12,
  },
  infoCard: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    shadowColor: '#000',
    shadowOffset: {
      width: 0,
      height: 2,
    },
    shadowOpacity: 0.05,
    shadowRadius: 3,
    elevation: 2,
  },
  cardSpacing: {
    marginTop: 12,
  },
  infoRow: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 8,
  },
  infoIcon: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: '#F0F8FF',
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 12,
  },
  infoContent: {
    flex: 1,
  },
  infoLabel: {
    fontSize: 12,
    color: '#666',
    marginBottom: 4,
  },
  infoValue: {
    fontSize: 16,
    fontWeight: '500',
    color: '#333',
  },
  phoneNumber: {
    color: '#007AFF',
  },
  divider: {
    height: 1,
    backgroundColor: '#F0F0F0',
    marginVertical: 8,
  },
  bottomSpace: {
    height: 32,
  },
});
