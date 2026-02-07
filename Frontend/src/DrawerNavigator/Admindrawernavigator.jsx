import React from 'react';
import { createDrawerNavigator } from '@react-navigation/drawer';
import { TouchableOpacity, StyleSheet } from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import ProfileScreen from '../screen/ProfileScreen';
import MonthlyReportScreen from '../screen/MonthlyReportScreen';
import AddEmployeeScreen from '../screen/Admin/AddEmployeeScreen';
import EmployeeListScreen from '../screen/Admin/EmployeeListScreen';
import CustomDrawerContent from './Customdrawercontent';
import MarkAbsentScreen from '../screen/MarkAbsentScreen';

const Drawer = createDrawerNavigator();

const AdminDrawerNavigator = () => {
  console.log('Inside Admin Drawer Navigator');

  // Menu configuration for Admin
  const menuConfig = [
    {
      name: 'AddEmployee',
      label: 'Add Employee',
      icon: 'person-add',
      iconSet: 'MaterialIcons',
      route: 'AddEmployee',
    },
    {
      name: 'All',
      label: 'All Employees',
      icon: 'people',
      iconSet: 'MaterialIcons',
      route: 'All',
    },
    {
      name: 'report',
      label: 'Monthly Report',
      icon: 'description',
      iconSet: 'MaterialIcons',
      route: 'report',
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
  //     label: 'Add New Employee',
  //     icon: 'person-add',
  //     iconSet: 'MaterialIcons',
  //     route: 'AddEmployee',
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
        name="AddEmployee"
        component={AddEmployeeScreen}
        options={({ navigation }) => ({
          title: 'Add Employee',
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
        name="All"
        component={EmployeeListScreen}
        options={({ navigation }) => ({
          title: 'All Employees',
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
        name="report"
        component={MonthlyReportScreen}
        options={({ navigation, route }) => ({
          title: 'Monthly Report',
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
              style={{ marginRight: 16 }}
              onPress={() => {
                // call function from screen using navigation params
                route.params?.onDownload?.();
              }}
            >
              <MaterialIcons name="download" size={24} color="#007AFF" />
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

export default AdminDrawerNavigator;

const styles = StyleSheet.create({
  menuButton: {
    marginLeft: 16,
    width: 40,
    height: 40,
    justifyContent: 'center',
    alignItems: 'center',
  },
});
