import React from 'react';
import { createDrawerNavigator } from '@react-navigation/drawer';
import { TouchableOpacity, StyleSheet } from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import HomeScreen from '../screen/HomeScreen';
import ProfileScreen from '../screen/ProfileScreen';
import SalarySlipScreen from '../screen/SalarySlipScreen';
import CustomDrawerContent from './Customdrawercontent';
const Drawer = createDrawerNavigator();

const EmployeeDrawerNavigator = () => {
  // Menu configuration for Employee

  const menuConfig = [
    {
      name: 'Home',
      label: 'Dashboard',
      icon: 'dashboard',
      iconSet: 'MaterialIcons',
      route: 'Home',
    },
    {
      name: 'SalarySlip',
      label: 'Salary Slips',
      icon: 'receipt-long',
      iconSet: 'MaterialIcons',
      route: 'SalarySlip',
    },
    {
      name: 'Profile',
      label: 'My Profile',
      icon: 'person',
      iconSet: 'MaterialIcons',
      route: 'Profile',
    },
  ];

  // Quick actions for Employee
  const quickActions = [
    {
      label: 'Request Leave',
      icon: 'add-circle-outline',
      iconSet: 'MaterialIcons',
      route: 'AddLeave',
    },
  ];

  return (
    <Drawer.Navigator
      drawerContent={props => (
        <CustomDrawerContent
          {...props}
          menuConfig={menuConfig}
          quickActions={quickActions}
        />
      )}
      screenOptions={{
        drawerStyle: {
          width: 280,
        },
        headerStyle: {
          backgroundColor: '#fff',
          elevation: 0,
          shadowOpacity: 0,
          borderBottomWidth: 1,
          borderBottomColor: '#E0E0E0',
        },
        headerTintColor: '#333',
        headerTitleStyle: {
          fontWeight: '600',
          fontSize: 18,
        },
      }}
    >
      <Drawer.Screen
        name="Home"
        component={HomeScreen}
        options={({ navigation }) => ({
          title: 'Dashboard',
          headerLeft: () => (
            <TouchableOpacity
              style={styles.menuButton}
              onPress={() => navigation.toggleDrawer()}
            >
              <MaterialIcons name="menu" size={24} color="#333" />
            </TouchableOpacity>
          ),
          headerRight: () => (
            <TouchableOpacity
              style={styles.addButton}
              onPress={() => navigation.navigate('AddLeave')}
            >
              <MaterialIcons name="add" size={24} color="#fff" />
            </TouchableOpacity>
          ),
          drawerItemStyle: { display: 'none' },
        })}
      />

      <Drawer.Screen
        name="SalarySlip"
        component={SalarySlipScreen}
        options={({ navigation }) => ({
          title: 'Salary Slips',
          headerLeft: () => (
            <TouchableOpacity
              style={styles.menuButton}
              onPress={() => navigation.toggleDrawer()}
            >
              <MaterialIcons name="menu" size={24} color="#333" />
            </TouchableOpacity>
          ),
          drawerItemStyle: { display: 'none' },
        })}
      />

      <Drawer.Screen
        name="Profile"
        component={ProfileScreen}
        options={({ navigation }) => ({
          title: 'My Profile',
          headerLeft: () => (
            <TouchableOpacity
              style={styles.menuButton}
              onPress={() => navigation.toggleDrawer()}
            >
              <MaterialIcons name="menu" size={24} color="#333" />
            </TouchableOpacity>
          ),
          drawerItemStyle: { display: 'none' },
        })}
      />
    </Drawer.Navigator>
  );
};

export default EmployeeDrawerNavigator;

const styles = StyleSheet.create({
  menuButton: {
    marginLeft: 16,
    width: 40,
    height: 40,
    justifyContent: 'center',
    alignItems: 'center',
  },
  addButton: {
    backgroundColor: '#007AFF',
    width: 40,
    height: 40,
    borderRadius: 20,
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 16,
    shadowColor: '#007AFF',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 4,
    elevation: 4,
  },
});
