import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  Image,
  ActivityIndicator,
  Alert,
  Linking,
} from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import { useAuth } from '../auth/AuthContext';
import { getProfile } from '../api/api';

const ProfileScreen = ({ navigation }) => {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const { logout } = useAuth();

  useEffect(() => {
    const unsubscribe = navigation.addListener('focus', () => {
      fetchProfile();
    });

    return unsubscribe;
  }, [navigation]);

  useEffect(() => {
    // Update header after profile loads
    navigation.setOptions({
      headerRight: () => (
        <TouchableOpacity
          onPress={() => navigation.navigate('EditProfile', { profile })}
          style={{ marginRight: 16 }}
        >
          <MaterialIcons name="edit" size={24} color="#007AFF" />
        </TouchableOpacity>
      ),
      title: 'Profile',
    });
  }, [navigation, profile]);

  const fetchProfile = async () => {
    try {
      setLoading(true);
      const response = await getProfile();
      console.log(response);

      if (response && response.data) {
        setProfile(response.data);
      } else if (response) {
        setProfile(response);
      }
    } catch (error) {
      console.error('Error fetching profile:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleEditProfile = () => {
    navigation.navigate('EditProfile', { profile });
  };

  const handleChangePassword = () => {
    console.log('Change password');
    navigation.navigate('ChangePassword');
  };

  const handleUploadPhoto = () => {
    // Navigate to edit profile screen
    handleEditProfile();
  };

  const handlePhoneCall = phoneNumber => {
    if (phoneNumber) {
      Linking.openURL(`tel:${phoneNumber}`);
    }
  };

  const handleLogout = () => {
    Alert.alert(
      'Logout',
      'Are you sure you want to logout?',
      [
        {
          text: 'Cancel',
          style: 'cancel',
        },
        {
          text: 'Logout',
          style: 'destructive',
          onPress: async () => {
            try {
              await logout();
            } catch (error) {
              console.error('Logout error:', error);
              Alert.alert('Error', 'Failed to logout. Please try again.');
            }
          },
        },
      ],
      { cancelable: true },
    );
  };

  if (loading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#007AFF" />
      </View>
    );
  }

  if (!profile) {
    return (
      <View style={styles.errorContainer}>
        <Text style={styles.errorText}>Failed to load profile</Text>
      </View>
    );
  }

  const getInitials = () => {
    if (!profile || !profile.firstName || !profile.lastName) {
      return 'U';
    }
    return `${profile.firstName.charAt(0)}${profile.lastName.charAt(0)}`;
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

  return (
    <View style={styles.container}>
      {/* <View style={styles.header}>
        <Text style={styles.headerTitle}>Profile</Text>
        <TouchableOpacity onPress={handleEditProfile}>
          <MaterialIcons name="edit" size={24} color="#007AFF" />
        </TouchableOpacity>
      </View> */}

      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.profileHeader}>
          <TouchableOpacity
            style={styles.avatarContainer}
            onPress={handleUploadPhoto}
          >
            {profile.profilePhoto ? (
              <Image
                source={{ uri: profile.profilePhoto }}
                style={styles.avatar}
              />
            ) : (
              <View style={styles.avatarPlaceholder}>
                <Text style={styles.avatarText}>{getInitials()}</Text>
              </View>
            )}
            <View style={styles.cameraIcon}>
              <MaterialIcons name="camera-alt" size={16} color="#fff" />
            </View>
          </TouchableOpacity>

          <Text
            style={styles.name}
          >{`${profile.firstName} ${profile.lastName}`}</Text>
          {profile.designation && (
            <Text style={styles.designation}>{profile.designation}</Text>
          )}
          <Text style={styles.employeeCode}>{profile.employeeCode}</Text>

          <View style={styles.rolesContainer}>
            {profile.role.map((role, index) => (
              <View key={index} style={styles.roleBadge}>
                <Text style={styles.roleText}>{role}</Text>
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
                <Text
                  style={styles.infoValue}
                >{`${profile.firstName} ${profile.lastName}`}</Text>
              </View>
            </View>

            <View style={styles.divider} />

            <View style={styles.infoRow}>
              <View style={styles.infoIcon}>
                <MaterialIcons name="email" size={20} color="#007AFF" />
              </View>
              <View style={styles.infoContent}>
                <Text style={styles.infoLabel}>Email</Text>
                <Text style={styles.infoValue}>{profile.email}</Text>
              </View>
            </View>

            {profile.phone && (
              <>
                <View style={styles.divider} />
                <TouchableOpacity
                  style={styles.infoRow}
                  onPress={() => handlePhoneCall(profile.phone)}
                >
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="phone" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Phone</Text>
                    <Text style={[styles.infoValue, styles.phoneNumber]}>
                      {profile.phone}
                    </Text>
                  </View>
                  <MaterialIcons name="call" size={20} color="#007AFF" />
                </TouchableOpacity>
              </>
            )}

            {profile.dateOfBirth && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="cake" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Date of Birth</Text>
                    <Text style={styles.infoValue}>
                      {formatDate(profile.dateOfBirth)}
                    </Text>
                  </View>
                </View>
              </>
            )}

            {profile.gender && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="wc" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Gender</Text>
                    <Text style={styles.infoValue}>
                      {profile.gender.charAt(0) +
                        profile.gender.slice(1).toLowerCase()}
                    </Text>
                  </View>
                </View>
              </>
            )}

            {profile.address && (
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
                      {formatAddress(profile.address)}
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
                <Text style={styles.infoValue}>{profile.employeeCode}</Text>
              </View>
            </View>

            <View style={styles.divider} />

            <View style={styles.infoRow}>
              <View style={styles.infoIcon}>
                <MaterialIcons name="business" size={20} color="#007AFF" />
              </View>
              <View style={styles.infoContent}>
                <Text style={styles.infoLabel}>Department</Text>
                <Text style={styles.infoValue}>{profile.department}</Text>
              </View>
            </View>

            {profile.designation && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="work" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Designation</Text>
                    <Text style={styles.infoValue}>{profile.designation}</Text>
                  </View>
                </View>
              </>
            )}

            {profile.dateOfJoining && (
              <>
                <View style={styles.divider} />
                <View style={styles.infoRow}>
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="event" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Date of Joining</Text>
                    <Text style={styles.infoValue}>
                      {formatDate(profile.dateOfJoining)}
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
                  {formatSalary(profile.baseSalary)}
                </Text>
              </View>
            </View>
          </View>
        </View>

        {/* Manager Information */}
        {profile.managerDto && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Manager</Text>

            <TouchableOpacity
              style={styles.infoCard}
              onPress={() =>
                navigation.push('EmployeeDetail', {
                  employeeId: profile.managerDto.id,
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
                    {profile.managerDto.firstName} {profile.managerDto.lastName}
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
                    {profile.managerDto.employeeCode}
                  </Text>
                </View>
              </View>

              {profile.managerDto.phone && (
                <>
                  <View style={styles.divider} />
                  <View style={styles.infoRow}>
                    <View style={styles.infoIcon}>
                      <MaterialIcons name="phone" size={20} color="#007AFF" />
                    </View>
                    <View style={styles.infoContent}>
                      <Text style={styles.infoLabel}>Phone</Text>
                      <Text style={[styles.infoValue, styles.phoneNumber]}>
                        {profile.managerDto.phone}
                      </Text>
                    </View>
                  </View>
                </>
              )}
            </TouchableOpacity>
          </View>
        )}

        {/* Subordinates */}
        {profile.subordinates && profile.subordinates.length > 0 && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Team</Text>

            <TouchableOpacity
              style={styles.infoCard}
              onPress={() =>
                navigation.navigate('SubordinatesList', {
                  subordinates: profile.subordinates,
                  managerName: `${profile.firstName} ${profile.lastName}`,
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
                    {profile.subordinates.length}{' '}
                    {profile.subordinates.length === 1 ? 'member' : 'members'}
                  </Text>
                </View>
                <MaterialIcons name="chevron-right" size={24} color="#C7C7CC" />
              </View>
            </TouchableOpacity>
          </View>
        )}

        {/* Emergency Contact */}
        {profile.emergencyContact && profile.emergencyContact.length > 0 && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Emergency Contact</Text>

            {profile.emergencyContact.map((contact, index) => (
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

        {/* Security */}
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Security</Text>

          <TouchableOpacity
            style={styles.actionCard}
            onPress={handleChangePassword}
          >
            <View style={styles.infoIcon}>
              <MaterialIcons name="lock" size={20} color="#007AFF" />
            </View>
            <Text style={styles.actionText}>Change Password</Text>
            <MaterialIcons name="chevron-right" size={24} color="#999" />
          </TouchableOpacity>
        </View>

        {/* Logout */}
        <View style={styles.section}>
          <TouchableOpacity style={styles.actionCard} onPress={handleLogout}>
            <View style={[styles.infoIcon, styles.logoutIcon]}>
              <MaterialIcons name="logout" size={20} color="#F44336" />
            </View>
            <Text style={[styles.actionText, styles.logoutText]}>Logout</Text>
            <MaterialIcons name="chevron-right" size={24} color="#999" />
          </TouchableOpacity>
        </View>

        <View style={styles.bottomSpace} />
      </ScrollView>
    </View>
  );
};

export default ProfileScreen;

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
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#F5F5F5',
  },
  errorContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#F5F5F5',
  },
  errorText: {
    fontSize: 16,
    color: '#999',
  },
  profileHeader: {
    backgroundColor: '#fff',
    paddingVertical: 32,
    paddingHorizontal: 16,
    alignItems: 'center',
    borderBottomWidth: 1,
    borderBottomColor: '#E0E0E0',
  },
  avatarContainer: {
    position: 'relative',
    marginBottom: 16,
  },
  avatar: {
    width: 100,
    height: 100,
    borderRadius: 50,
  },
  avatarPlaceholder: {
    width: 100,
    height: 100,
    borderRadius: 50,
    backgroundColor: '#007AFF',
    justifyContent: 'center',
    alignItems: 'center',
  },
  avatarText: {
    fontSize: 36,
    fontWeight: 'bold',
    color: '#fff',
  },
  cameraIcon: {
    position: 'absolute',
    bottom: 0,
    right: 0,
    backgroundColor: '#007AFF',
    width: 32,
    height: 32,
    borderRadius: 16,
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 3,
    borderColor: '#fff',
  },
  name: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#333',
    marginBottom: 4,
  },
  designation: {
    fontSize: 16,
    color: '#666',
    marginBottom: 4,
  },
  employeeCode: {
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
  roleBadge: {
    backgroundColor: '#E3F2FD',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
  },
  roleText: {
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
  actionCard: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 12,
    shadowColor: '#000',
    shadowOffset: {
      width: 0,
      height: 2,
    },
    shadowOpacity: 0.05,
    shadowRadius: 3,
    elevation: 2,
  },
  logoutIcon: {
    backgroundColor: '#FFEBEE',
  },
  logoutText: {
    color: '#F44336',
  },
  actionText: {
    flex: 1,
    fontSize: 16,
    fontWeight: '500',
    color: '#333',
    marginLeft: 12,
  },
  bottomSpace: {
    height: 32,
  },
});
