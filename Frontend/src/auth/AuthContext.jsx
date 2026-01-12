import React, { createContext, useState, useEffect, useContext } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { decode as base64Decode } from 'base-64';
import { setLogoutHandler } from '../helper/logoutHelper';
import { Alert } from 'react-native';

const AuthContext = createContext();

function decodeJWT(token) {
  try {
    const payload = token.split('.')[1];
    return JSON.parse(base64Decode(payload));
  } catch {
    return null;
  }
}

function isTokenExpired(token) {
  const decoded = decodeJWT(token);
  if (!decoded?.exp) return true;
  return decoded.exp < Date.now() / 1000;
}

export const AuthProvider = ({ children }) => {
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [roles, setRoles] = useState([]);
  const [user, setUser] = useState(null);

  useEffect(() => {
    setLogoutHandler(() => {
      setIsLoggedIn(false);
      setUser(null);
      setRoles([]);
      Alert.alert('Oppss...', 'Session expires. Login Again.');
    });
  }, []);

  useEffect(() => {
    restoreSession();
  }, []);

  const restoreSession = async () => {
    try {
      const token = await AsyncStorage.getItem('token');
      const roles = await AsyncStorage.getItem('roles');

      if (token && !isTokenExpired(token)) {
        setIsLoggedIn(true);
        setRoles(JSON.parse(roles || '[]'));
      } else {
        setIsLoggedIn(false);
      }
    } catch (error) {
      console.log('Restore session error:', error);
      setIsLoggedIn(false);
    } finally {
      setIsLoading(false);
    }
  };

  const login = async data => {
    await AsyncStorage.setItem('token', data.token);
    await AsyncStorage.setItem('roles', JSON.stringify(data.role));

    setIsLoggedIn(true);
    setRoles(data.role);
    setUser(data);
  };

  const logout = async () => {
    await AsyncStorage.clear();
    setIsLoggedIn(false);
    setRoles([]);
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{
        isLoggedIn,
        isLoading,
        roles,
        user,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
