import React from 'react';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import HomeScreen from '../screen/HomeScreen';
import Icon from 'react-native-vector-icons/FontAwesome5';
import Ionicons from 'react-native-vector-icons/Ionicons';
import ProfileScreen from '../screen/ProfileScreen';
import SalarySlipScreen from '../screen/SalarySlipScreen';
import { useAuth } from '../auth/AuthContext';

const Tab = createBottomTabNavigator();

const EmployeeTabNavigator = () => {
  const { isOnlyEmployee } = useAuth();

  return (
    <Tab.Navigator
      initialRouteName="Home"
      screenOptions={({ route }) => ({
        headerShown: false,
        tabBarIcon: ({ focused, color, size }) => {
          let iconName = '';
          if (route.name == 'Home') iconName = 'home';
          else if (route.name == 'Profile')
            return (
              <Ionicons
                name="person-circle-outline"
                size={size}
                color={color}
              />
            );
          else if (route.name == 'SalarySlip')
            return (
              <Ionicons name="receipt-outline" size={size} color={color} />
            );
          else iconName = 'sign-out-alt';

          return <Icon name={iconName} size={size} color={color} />;
        },
        tabBarActiveTintColor: '#007AFF',
        tabBarInactiveTintColor: '#ccc',
      })}
    >
      <Tab.Screen name="Home" component={HomeScreen} />
      <Tab.Screen name="SalarySlip" component={SalarySlipScreen} />
      <Tab.Screen name="Profile" component={ProfileScreen} />
      {/* {!isOnlyEmployee && (
        <Tab.Screen name="AddEmployee" component={AddEmployeeScreen} />
      )} */}
    </Tab.Navigator>
  );
};

export default EmployeeTabNavigator;
