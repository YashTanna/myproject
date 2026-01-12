import React from 'react';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import Icon from 'react-native-vector-icons/FontAwesome5';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import ProfileScreen from '../screen/ProfileScreen';
import MonthlyReportScreen from '../screen/MonthlyReportScreen';
import AddEmployeeScreen from '../screen/Admin/AddEmployeeScreen';
import EmployeeListScreen from '../screen/Admin/EmployeeListScreen';

const Tab = createBottomTabNavigator();

const AdminTabNavigator = () => {
  console.log('Inside Admin Tab Navigator');

  return (
    <Tab.Navigator
      initialRouteName="AddEmployee"
      screenOptions={({ route }) => ({
        headerShown: false,
        tabBarIcon: ({ color, size }) => {
          let iconName;
          if (route.name === 'AddEmployee') iconName = 'user-plus';
          else if (route.name === 'Profile') iconName = 'user';
          else if (route.name === 'Logout') iconName = 'sign-out-alt';
          else if (route.name === 'All') iconName = 'users';
          else if (route.name === 'report')
            return (
              <MaterialIcons name="description" size={size - 2} color={color} />
            );
          return <Icon name={iconName} size={size} color={color} />;
        },
        tabBarActiveTintColor: '#007AFF',
        tabBarInactiveTintColor: '#ccc',
      })}
    >
      <Tab.Screen name="AddEmployee" component={AddEmployeeScreen} />
      <Tab.Screen name="All" component={EmployeeListScreen} />
      <Tab.Screen name="report" component={MonthlyReportScreen} />
      <Tab.Screen name="Profile" component={ProfileScreen} />
    </Tab.Navigator>
  );
};

export default AdminTabNavigator;
