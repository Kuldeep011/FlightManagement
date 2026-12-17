"use client";

import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
} from "react";
import { apiRequest } from "@/lib/api";
import { AuthResponse, CustomerCategory, Role, UserResponse } from "@/types/api";

export interface AuthUser {
  userId: number;
  userName: string;
  role: Role;
  token: string;
}

export interface RegisterPayload {
  userName: string;
  password: string;
  customerCategory: CustomerCategory;
  phone: number;
  emailId: string;
  address1?: string;
  address2?: string;
  city?: string;
  state?: string;
  country?: string;
  zipCode?: number;
  dob?: string;
}

interface AuthContextValue {
  user: AuthUser | null;
  loading: boolean;
  login: (username: string, password: string) => Promise<AuthUser>;
  register: (payload: RegisterPayload) => Promise<UserResponse>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    try {
      const token = localStorage.getItem("easygo_token");
      const rawUser = localStorage.getItem("easygo_user");
      if (token && rawUser) {
        const parsed = JSON.parse(rawUser) as AuthUser;
        setUser(parsed);
      }
    } catch {
      localStorage.removeItem("easygo_token");
      localStorage.removeItem("easygo_user");
    } finally {
      setLoading(false);
    }
  }, []);

  const login = useCallback(async (username: string, password: string) => {
    const res = await apiRequest<AuthResponse>("/auth/login", {
      method: "POST",
      body: JSON.stringify({ username, password }),
    });
    const authUser: AuthUser = {
      userId: res.userId,
      userName: res.userName,
      role: res.role,
      token: res.token,
    };
    localStorage.setItem("easygo_token", res.token);
    localStorage.setItem("easygo_user", JSON.stringify(authUser));
    setUser(authUser);
    return authUser;
  }, []);

  const register = useCallback(async (payload: RegisterPayload) => {
    return apiRequest<UserResponse>("/auth/register", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  }, []);

  const logout = useCallback(async () => {
    if (user) {
      try {
        await apiRequest<void>(`/auth/logout/${user.userId}`, {
          method: "POST",
        });
      } catch {
        // Ignore network/token errors on logout
      }
    }
    localStorage.removeItem("easygo_token");
    localStorage.removeItem("easygo_user");
    setUser(null);
  }, [user]);

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return ctx;
}
