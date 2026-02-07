import React from 'react';
import { createDrawerNavigator } from '@react-navigation/drawer';
import { TouchableOpacity, StyleSheet } from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import ProfileScreen from '../screen/ProfileScreen';
import LeaveApprovalScreen from '../screen/LeaveApprovalScreen';
import SalarySlipScreen from '../screen/SalarySlipScreen';
import CustomDrawerContent from './Customdrawercontent';
import MarkAbsentScreen from '../screen/MarkAbsentScreen';

const Drawer = createDrawerNavigator();

const HRDrawerNavigator = () => {
  // Menu configuration for HR
  const menuConfig = [
    {
      name: 'ApproveLeave',
      label: 'Approve Leave',
      icon: 'check-circle',
      iconSet: 'MaterialIcons',
      route: 'ApproveLeave',
    },
    {
      name: 'SalarySlip',
      label: 'Salary Slips',
      icon: 'receipt-long',
      iconSet: 'MaterialIcons',
      route: 'SalarySlip',
    },
    {
      name: 'Attendance',
      label: 'Attendance',
      icon: 'person',
      iconSet: 'MaterialIcons',
      route: 'Attendance',
    },
    {
      name: 'Profile',
      label: 'My Profile',
      icon: 'person',
      iconSet: 'MaterialIcons',
      route: 'Profile',
    },
  ];

  // Quick actions (optional)
  // const quickActions = [
  //   {
  //     label: 'Pending Approvals',
  //     icon: 'pending-actions',
  //     iconSet: 'MaterialIcons',
  //     route: 'ApproveLeave',
  //   },
  // ];

  return (
    <Drawer.Navigator
      drawerContent={props => (
        <CustomDrawerContent
          {...props}
          menuConfig={menuConfig}
          // quickActions={quickActions}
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
        name="ApproveLeave"
        component={LeaveApprovalScreen}
        options={({ navigation }) => ({
          title: 'Approve Leave',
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
        name="Attendance"
        component={MarkAbsentScreen}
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

export default HRDrawerNavigator;

const styles = StyleSheet.create({
  menuButton: {
    marginLeft: 16,
    width: 40,
    height: 40,
    justifyContent: 'center',
    alignItems: 'center',
  },
});
