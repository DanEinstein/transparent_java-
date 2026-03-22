import { createContext, useContext, useState, useEffect } from "react";
import { authAPI } from "../api/apiService";

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  useEffect(() => {
    const token = localStorage.getItem("authToken");
    if (!token) {
      setLoading(false);
      return;
    }

    // Instantly restore the stored user so the name shows without waiting for the API
    const storedUser = localStorage.getItem("user");
    if (storedUser) {
      try {
        const parsed = JSON.parse(storedUser);
        setUser(parsed);
        setIsAuthenticated(true);
        setLoading(false); // render immediately with cached data
      } catch (_) {
        /* invalid JSON — fall through to full check */
      }
    }

    // Then verify the token with the backend and refresh user data
    checkAuthStatus();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const checkAuthStatus = async () => {
    try {
      const response = await authAPI.getCurrentUser();
      const apiWrapper = response.data;

      // The backend wraps every response in { success, status_code, data, message }
      if (!apiWrapper || apiWrapper.success === false) {
        logout();
        return;
      }

      // data = { user: { id, firstName, lastName, name, role, ... } }
      const freshUser = apiWrapper?.data?.user || apiWrapper?.data;
      if (freshUser) {
        setUser(freshUser);
        localStorage.setItem("user", JSON.stringify(freshUser));
        setIsAuthenticated(true);
      }
    } catch (error) {
      console.error("Failed to verify authentication:", error);
      logout();
    } finally {
      setLoading(false);
    }
  };

  const login = async (credentials) => {
    try {
      const response = await authAPI.login(credentials);
      const apiWrapper = response.data;

      if (apiWrapper && apiWrapper.success === false) {
        return {
          success: false,
          error: apiWrapper.message || "Login failed",
        };
      }

      // data = { user: {...}, token: "..." }
      const payload = apiWrapper?.data || apiWrapper;
      const { user, token } = payload;

      localStorage.setItem("authToken", token);
      localStorage.setItem("user", JSON.stringify(user));

      setUser(user);
      setIsAuthenticated(true);

      return { success: true, user };
    } catch (error) {
      console.error("Login failed:", error);
      return {
        success: false,
        error: error.response?.data?.message || error.message || "Login failed",
      };
    }
  };

  const logout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    setUser(null);
    setIsAuthenticated(false);
  };

  const register = async (userData) => {
    try {
      const response = await authAPI.register(userData);
      const apiWrapper = response.data;

      if (apiWrapper && apiWrapper.success === false) {
        return {
          success: false,
          error: apiWrapper.message || "Registration failed",
        };
      }

      const payload = apiWrapper?.data || apiWrapper;
      const { user, token } = payload;

      localStorage.setItem("authToken", token);
      localStorage.setItem("user", JSON.stringify(user));

      setUser(user);
      setIsAuthenticated(true);

      return { success: true, user };
    } catch (error) {
      console.error("Registration failed:", error);
      return {
        success: false,
        error: error.response?.data?.message || "Registration failed",
      };
    }
  };

  const value = {
    user,
    isAuthenticated,
    loading,
    login,
    register,
    logout,
    checkAuthStatus,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
