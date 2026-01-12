// // SubordinatesListScreen.js
// import React from 'react';
// import {
//   StyleSheet,
//   View,
//   Text,
//   FlatList,
//   TouchableOpacity,
//   Image,
// } from 'react-native';
// import MaterialIcons from 'react-native-vector-icons/MaterialIcons';

// const SubordinatesListScreen = ({ navigation, route }) => {
//   const { subordinates, managerName } = route.params;

//   const getInitials = (firstName, lastName) => {
//     return `${firstName.charAt(0)}${lastName.charAt(0)}`;
//   };

//   const renderSubordinate = ({ item }) => (
//     <TouchableOpacity
//       style={styles.card}
//       onPress={() =>
//         navigation.push('EmployeeDetail', {
//           employeeId: item.id,
//         })
//       }
//     >
//       <View style={styles.cardContent}>
//         {item.profilePhoto ? (
//           <Image source={{ uri: item.profilePhoto }} style={styles.avatar} />
//         ) : (
//           <View style={styles.avatarPlaceholder}>
//             <Text style={styles.avatarText}>
//               {getInitials(item.firstName, item.lastName)}
//             </Text>
//           </View>
//         )}

//         <View style={styles.cardInfo}>
//           <Text style={styles.cardName}>
//             {item.firstName} {item.lastName}
//           </Text>
//           <Text style={styles.cardEmail}>{item.employeeCode}</Text>
//           {item.designation && (
//             <Text style={styles.cardDesignation}>{item.designation}</Text>
//           )}
//         </View>

//         <MaterialIcons name="chevron-right" size={24} color="#C7C7CC" />
//       </View>
//     </TouchableOpacity>
//   );

//   return (
//     <View style={styles.container}>
//       <View style={styles.header}>
//         <TouchableOpacity onPress={() => navigation.goBack()}>
//           <MaterialIcons name="arrow-back" size={24} color="#333" />
//         </TouchableOpacity>
//         <Text style={styles.headerTitle}>Team Members</Text>
//         <View style={{ width: 24 }} />
//       </View>

//       <View style={styles.managerInfo}>
//         <MaterialIcons name="person" size={20} color="#666" />
//         <Text style={styles.managerText}>Reports to: {managerName}</Text>
//       </View>

//       <View style={styles.countContainer}>
//         <Text style={styles.countText}>
//           {subordinates.length}{' '}
//           {subordinates.length === 1 ? 'member' : 'members'}
//         </Text>
//       </View>

//       <FlatList
//         data={subordinates}
//         renderItem={renderSubordinate}
//         keyExtractor={item => item.id.toString()}
//         contentContainerStyle={styles.listContent}
//         showsVerticalScrollIndicator={false}
//       />
//     </View>
//   );
// };

// export default SubordinatesListScreen;

// const styles = StyleSheet.create({
//   container: {
//     flex: 1,
//     backgroundColor: '#F5F5F5',
//   },
//   header: {
//     flexDirection: 'row',
//     justifyContent: 'space-between',
//     alignItems: 'center',
//     paddingHorizontal: 16,
//     paddingVertical: 16,
//     backgroundColor: '#fff',
//     borderBottomWidth: 1,
//     borderBottomColor: '#E0E0E0',
//   },
//   headerTitle: {
//     fontSize: 20,
//     fontWeight: '600',
//     color: '#333',
//   },
//   managerInfo: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     paddingHorizontal: 16,
//     paddingVertical: 12,
//     backgroundColor: '#F0F8FF',
//     gap: 8,
//   },
//   managerText: {
//     fontSize: 14,
//     color: '#666',
//     fontWeight: '500',
//   },
//   countContainer: {
//     paddingHorizontal: 16,
//     paddingVertical: 12,
//   },
//   countText: {
//     fontSize: 14,
//     color: '#666',
//     fontWeight: '500',
//   },
//   listContent: {
//     paddingHorizontal: 16,
//     paddingBottom: 16,
//   },
//   card: {
//     backgroundColor: '#fff',
//     borderRadius: 12,
//     marginBottom: 12,
//     borderWidth: 1,
//     borderColor: '#E0E0E0',
//     shadowColor: '#000',
//     shadowOffset: {
//       width: 0,
//       height: 2,
//     },
//     shadowOpacity: 0.05,
//     shadowRadius: 3,
//     elevation: 2,
//   },
//   cardContent: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     padding: 16,
//   },
//   avatar: {
//     width: 50,
//     height: 50,
//     borderRadius: 25,
//   },
//   avatarPlaceholder: {
//     width: 50,
//     height: 50,
//     borderRadius: 25,
//     backgroundColor: '#007AFF',
//     justifyContent: 'center',
//     alignItems: 'center',
//   },
//   avatarText: {
//     fontSize: 18,
//     fontWeight: 'bold',
//     color: '#fff',
//   },
//   cardInfo: {
//     flex: 1,
//     marginLeft: 12,
//   },
//   cardName: {
//     fontSize: 16,
//     fontWeight: '600',
//     color: '#333',
//     marginBottom: 4,
//   },
//   cardEmail: {
//     fontSize: 14,
//     color: '#666',
//     marginBottom: 2,
//   },
//   cardDesignation: {
//     fontSize: 12,
//     color: '#999',
//   },
// });

// SubordinatesListScreen.js
import React from 'react';
import {
  StyleSheet,
  View,
  Text,
  ScrollView,
  TouchableOpacity,
  Image,
  Linking,
} from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';

const SubordinatesListScreen = ({ navigation, route }) => {
  const { subordinates, managerName } = route.params;

  const getInitials = (firstName, lastName) => {
    return `${firstName.charAt(0)}${lastName.charAt(0)}`;
  };

  const handlePhoneCall = phoneNumber => {
    if (phoneNumber) {
      Linking.openURL(`tel:${phoneNumber}`);
    }
  };

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity onPress={() => navigation.goBack()}>
          <MaterialIcons name="arrow-back" size={24} color="#333" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Subordinates</Text>
        <View style={{ width: 24 }} />
      </View>

      <View style={styles.managerBanner}>
        <MaterialIcons name="person" size={20} color="#666" />
        <Text style={styles.managerText}>Manager: {managerName}</Text>
      </View>

      <View style={styles.countContainer}>
        <Text style={styles.countText}>
          {subordinates.length}{' '}
          {subordinates.length === 1 ? 'Subordinate' : 'Subordinates'}
        </Text>
      </View>

      <ScrollView
        style={styles.scrollView}
        contentContainerStyle={styles.scrollContent}
        showsVerticalScrollIndicator={false}
      >
        {subordinates.map((subordinate, index) => (
          <View
            key={subordinate.id}
            style={[styles.infoCard, index > 0 && styles.cardSpacing]}
          >
            <TouchableOpacity
              style={styles.cardHeader}
              onPress={() =>
                navigation.push('EmployeeDetail', {
                  employeeId: subordinate.id,
                })
              }
            >
              {subordinate.profilePhoto ? (
                <Image
                  source={{ uri: subordinate.profilePhoto }}
                  style={styles.avatar}
                />
              ) : (
                <View style={styles.avatarPlaceholder}>
                  <Text style={styles.avatarText}>
                    {getInitials(subordinate.firstName, subordinate.lastName)}
                  </Text>
                </View>
              )}

              <View style={styles.headerInfo}>
                <Text style={styles.name}>
                  {subordinate.firstName} {subordinate.lastName}
                </Text>
                <Text style={styles.employeeCode}>
                  {subordinate.employeeCode}
                </Text>
              </View>

              <MaterialIcons name="chevron-right" size={24} color="#C7C7CC" />
            </TouchableOpacity>

            <View style={styles.divider} />

            <View style={styles.infoRow}>
              <View style={styles.infoIcon}>
                <MaterialIcons name="badge" size={20} color="#007AFF" />
              </View>
              <View style={styles.infoContent}>
                <Text style={styles.infoLabel}>Employee Code</Text>
                <Text style={styles.infoValue}>{subordinate.employeeCode}</Text>
              </View>
            </View>

            {subordinate.phone && (
              <>
                <View style={styles.divider} />
                <TouchableOpacity
                  style={styles.infoRow}
                  onPress={() => handlePhoneCall(subordinate.phone)}
                >
                  <View style={styles.infoIcon}>
                    <MaterialIcons name="phone" size={20} color="#007AFF" />
                  </View>
                  <View style={styles.infoContent}>
                    <Text style={styles.infoLabel}>Phone</Text>
                    <Text style={[styles.infoValue, styles.phoneNumber]}>
                      {subordinate.phone}
                    </Text>
                  </View>
                  <MaterialIcons name="call" size={20} color="#007AFF" />
                </TouchableOpacity>
              </>
            )}
          </View>
        ))}

        <View style={styles.bottomSpace} />
      </ScrollView>
    </View>
  );
};

export default SubordinatesListScreen;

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
  managerBanner: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 12,
    backgroundColor: '#F0F8FF',
    gap: 8,
  },
  managerText: {
    fontSize: 14,
    color: '#666',
    fontWeight: '500',
  },
  countContainer: {
    paddingHorizontal: 16,
    paddingVertical: 12,
  },
  countText: {
    fontSize: 14,
    color: '#666',
    fontWeight: '500',
  },
  scrollView: {
    flex: 1,
  },
  scrollContent: {
    paddingHorizontal: 16,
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
  cardHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingBottom: 8,
  },
  avatar: {
    width: 50,
    height: 50,
    borderRadius: 25,
  },
  avatarPlaceholder: {
    width: 50,
    height: 50,
    borderRadius: 25,
    backgroundColor: '#007AFF',
    justifyContent: 'center',
    alignItems: 'center',
  },
  avatarText: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#fff',
  },
  headerInfo: {
    flex: 1,
    marginLeft: 12,
  },
  name: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 4,
  },
  employeeCode: {
    fontSize: 14,
    color: '#666',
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
