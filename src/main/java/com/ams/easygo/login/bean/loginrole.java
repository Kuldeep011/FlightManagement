package com.ams.easygo.login.bean;

public class loginrole {
	int userid;
	String usename;
	String role;
	boolean isactive;
	public String getRole() {
		return role;
	}public void setRole(String role) {
		this.role = role;
	}
	public int getUserid() {
		return userid;
	}
	public void setUserid(int userid) {
		this.userid = userid;
	}
	public String getUsename() {
		return usename;
	}
	public void setUsename(String usename) {
		this.usename = usename;
	}
	public boolean isIsactive() {
		return isactive;
	}
	public void setIsactive(boolean isactive) {
		this.isactive = isactive;
	}
	

	public loginrole(int userid,String usename,String role,boolean isactive) {
		this.role =role;
		this.usename =usename;
		this.userid = userid;
		this.isactive = isactive;
	}

	@Override
		public String toString() {
			// TODO Auto-generated method stub
			return "["+userid+","+usename+","+role+","+isactive+"]";
		}
}
