package com.ams.easygo.login.bean;

public class acknow {
int userid;
String usename;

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
public acknow(int userid,String usename) {
	this.usename =usename;
	this.userid = userid;
}



@Override
	public String toString() {
		return "["+userid+","+usename+"]";
	}
}
