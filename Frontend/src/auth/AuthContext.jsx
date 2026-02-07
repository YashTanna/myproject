// import { createContext, useState, useEffect, useContext } from 'react';
// import AsyncStorage from '@react-native-async-storage/async-storage';
// import { decode as base64Decode } from 'base-64';
// import { setLogoutHandler } from '../helper/logoutHelper';
// import { Alert } from 'react-native';

// const AuthContext = createContext();

// function decodeJWT(token) {
//   try {
//     const payload = token.split('.')[1];
//     return JSON.parse(base64Decode(payload));
//   } catch {
//     return null;
//   }
// }

// function isTokenExpired(token) {
//   const decoded = decodeJWT(token);
//   if (!decoded?.exp) return true;
//   return decoded.exp < Date.now() / 1000;
// }

// export const AuthProvider = ({ children }) => {
//   const [isLoggedIn, setIsLoggedIn] = useState(false);
//   const [isLoading, setIsLoading] = useState(true);
//   const [roles, setRoles] = useState([]);
//   const [user, setUser] = useState(null);

//   useEffect(() => {
//     setLogoutHandler(() => {
//       setIsLoggedIn(false);
//       setUser(null);
//       setRoles([]);
//       Alert.alert('Oppss...', 'Session expires. Login Again.');
//     });
//   }, []);

//   useEffect(() => {
//     restoreSession();
//   }, []);

//   const restoreSession = async () => {
//     try {
//       const storedData = await AsyncStorage.getItem('data');

//       if (!storedData) {
//         setIsLoggedIn(false);
//         return;
//       }

//       const data = JSON.parse(storedData);
//       const token = data.token;
//       const roles = data.role;

//       if (token && !isTokenExpired(token)) {
//         setIsLoggedIn(true);
//         setRoles(roles || []);
//         setUser(data);
//       } else {
//         setIsLoggedIn(false);
//         await AsyncStorage.removeItem('data');
//       }
//     } catch (error) {
//       console.log('Restore session error:', error);
//       setIsLoggedIn(false);
//     } finally {
//       setIsLoading(false);
//     }
//   };

//   const login = async data => {
//     const decoded = decodeJWT(data.token);
//     const rolesFromToken = decoded?.role || [];

//     setIsLoggedIn(true);
//     setRoles(rolesFromToken);
//     setUser(data);
//   };

//   const logout = async () => {
//     await AsyncStorage.clear();
//     setIsLoggedIn(false);
//     setRoles([]);
//     setUser(null);
//   };

//   return (
//     <AuthContext.Provider
//       value={{
//         isLoggedIn,
//         isLoading,
//         roles,
//         user,
//         login,
//         logout,
//       }}
//     >
//       {children}
//     </AuthContext.Provider>
//   );
// };

// export const useAuth = () => useContext(AuthContext);

// import { createContext, useState, useEffect, useContext } from 'react';
// import AsyncStorage from '@react-native-async-storage/async-storage';
// import { decode as base64Decode } from 'base-64';
// import { Alert } from 'react-native';
// import { setLogoutHandler } from '../helper/logoutHelper';

// const AuthContext = createContext();

// /* -------------------- JWT HELPERS -------------------- */

// function decodeJWT(token) {
//   try {
//     const payload = token.split('.')[1];
//     return JSON.parse(base64Decode(payload));
//   } catch (error) {
//     return null;
//   }
// }

// function isTokenExpired(token) {
//   const decoded = decodeJWT(token);
//   if (!decoded?.exp) return true;
//   return decoded.exp < Date.now() / 1000;
// }

// /* -------------------- PROVIDER -------------------- */

// export const AuthProvider = ({ children }) => {
//   const [isLoggedIn, setIsLoggedIn] = useState(false);
//   const [isLoading, setIsLoading] = useState(true);
//   const [roles, setRoles] = useState([]);
//   const [user, setUser] = useState(null);

//   /* -------- GLOBAL LOGOUT HANDLER -------- */
//   useEffect(() => {
//     setLogoutHandler(() => {
//       setIsLoggedIn(false);
//       setUser(null);
//       setRoles([]);
//       AsyncStorage.removeItem('auth');

//       Alert.alert('Oops...', 'Session expired. Please login again.');
//     });
//   }, []);

//   /* -------- RESTORE SESSION ON APP START -------- */
//   useEffect(() => {
//     restoreSession();
//   }, []);

//   const restoreSession = async () => {
//     try {
//       const stored = await AsyncStorage.getItem('token');

//       if (!stored) {
//         setIsLoggedIn(false);
//         return;
//       }

//       const data = JSON.parse(stored);
//       const token = data?.token;

//       if (!token || isTokenExpired(token)) {
//         await AsyncStorage.removeItem('token');
//         setIsLoggedIn(false);
//         return;
//       }

//       const decoded = decodeJWT(token);

//       setIsLoggedIn(true);
//       setRoles(decoded?.roles || []);
//       setUser(data);
//     } catch (error) {
//       console.log('Restore session error:', error);
//       setIsLoggedIn(false);
//     } finally {
//       setIsLoading(false);
//     }
//   };

//   /* -------------------- LOGIN -------------------- */
//   const login = async data => {
//     const token = data?.token;
//     if (!token) return;

//     const decoded = decodeJWT(token);

//     await AsyncStorage.setItem('token', JSON.stringify(data));

//     setIsLoggedIn(true);
//     setRoles(decoded?.roles || []);
//     setUser(data);
//   };

//   /* -------------------- LOGOUT -------------------- */
//   const logout = async () => {
//     await AsyncStorage.removeItem('token');

//     setIsLoggedIn(false);
//     setRoles([]);
//     setUser(null);
//   };

//   /* -------------------- CONTEXT -------------------- */
//   return (
//     <AuthContext.Provider
//       value={{
//         isLoggedIn,
//         isLoading,
//         roles,
//         user,
//         login,
//         logout,
//       }}
//     >
//       {children}
//     </AuthContext.Provider>
//   );
// };

// /* -------------------- HOOK -------------------- */
// export const useAuth = () => useContext(AuthContext);

import { createContext, useState, useEffect, useContext } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { decode as base64Decode } from 'base-64';
import { Alert } from 'react-native';
import { setLogoutHandler } from '../helper/logoutHelper';

const AuthContext = createContext();

/* -------------------- JWT HELPERS -------------------- */

function decodeJWT(token) {
  try {
    const payload = token.split('.')[1];
    return JSON.parse(base64Decode(payload));
  } catch (error) {
    return null;
  }
}

function isTokenExpired(token) {
  const decoded = decodeJWT(token);
  if (!decoded?.exp) return true;
  return decoded.exp < Date.now() / 1000;
}

/* -------------------- PROVIDER -------------------- */

export const AuthProvider = ({ children }) => {
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [roles, setRoles] = useState([]);
  const [user, setUser] = useState(null);

  /* -------- GLOBAL LOGOUT HANDLER -------- */
  useEffect(() => {
    setLogoutHandler(async () => {
      // Fixed: Now clears 'data' to match the rest of the file
      await AsyncStorage.removeItem('data');
      setIsLoggedIn(false);
      setUser(null);
      setRoles([]);

      Alert.alert('Oops...', 'Session expired. Please login again.');
    });
  }, []);

  /* -------- RESTORE SESSION ON APP START -------- */
  useEffect(() => {
    restoreSession();
  }, []);

  const restoreSession = async () => {
    try {
      // Key is 'data' to match your old code
      const storedData = await AsyncStorage.getItem('data');

      if (!storedData) {
        setIsLoggedIn(false);
        return;
      }

      const data = JSON.parse(storedData);
      const token = data?.token;
      // Matching old code: use data.role (singular)
      const rolesFromData = data?.role || [];

      if (token && !isTokenExpired(token)) {
        setIsLoggedIn(true);
        setRoles(rolesFromData);
        setUser(data);
      } else {
        await AsyncStorage.removeItem('data');
        setIsLoggedIn(false);
      }
    } catch (error) {
      console.log('Restore session error:', error);
      setIsLoggedIn(false);
    } finally {
      setIsLoading(false);
    }
  };

  /* -------------------- LOGIN -------------------- */
  const login = async data => {
    // data.token is stored inside the 'data' object
    const token = data?.token;
    if (!token) return;

    const decoded = decodeJWT(token);
    // Use the singular 'role' if that's what your backend provides
    const rolesFromToken = decoded?.role || data?.role || [];

    await AsyncStorage.setItem('data', JSON.stringify(data));

    setIsLoggedIn(true);
    setRoles(rolesFromToken);
    setUser(data);
  };

  /* -------------------- LOGOUT -------------------- */
  const logout = async () => {
    // Matches your old logic of clearing the 'data' key
    await AsyncStorage.removeItem('data');

    setIsLoggedIn(false);
    setRoles([]);
    setUser(null);
  };

  /* -------------------- CONTEXT -------------------- */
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

/* -------------------- HOOK -------------------- */
export const useAuth = () => useContext(AuthContext);
