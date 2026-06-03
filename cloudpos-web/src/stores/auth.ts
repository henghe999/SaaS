import { defineStore } from "pinia";

type UserRole = "merchant" | "platform";

interface AuthState {
  token: string;
  refreshToken: string;
  username: string;
  nickname: string;
  role: UserRole;
  tenantId: number;
}

const STORAGE_KEY = "cloudpos-auth";

function loadState(): AuthState {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) {
    return {
      token: "",
      refreshToken: "",
      username: "",
      nickname: "",
      role: "merchant",
      tenantId: 1
    };
  }
  return JSON.parse(raw) as AuthState;
}

export const useAuthStore = defineStore("auth", {
  state: (): AuthState => loadState(),
  getters: {
    isLoggedIn: (state) => Boolean(state.token)
  },
  actions: {
    setAuth(payload: Partial<AuthState>) {
      Object.assign(this, payload);
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.$state));
    },
    logout() {
      this.token = "";
      this.refreshToken = "";
      this.username = "";
      this.nickname = "";
      this.role = "merchant";
      this.tenantId = 1;
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.$state));
    }
  }
});
