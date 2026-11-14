package by.bseu.pp.lab07;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


final class JdbcTrace implements ConnectionProvider {
    final ConnectionProvider delegate;
    final List<Object> resources=new ArrayList<>();
    final List<String> sql=new ArrayList<>();
    int opens,plainStatements;
    boolean failExecute,failMapping;
    JdbcTrace(ConnectionProvider delegate){this.delegate=delegate;}
    @Override public Connection openConnection() throws SQLException {
        opens++;return wrap(delegate.openConnection(),Connection.class);
    }
    @SuppressWarnings("unchecked")
    private <T> T wrap(T target,Class<T> type) {
        resources.add(target);
        return (T) java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)->{
            String name=method.getName();
            if(type==Connection.class && name.equals("createStatement"))plainStatements++;
            if(type==Connection.class && name.equals("prepareStatement"))sql.add((String)args[0]);
            if(type==PreparedStatement.class && name.startsWith("execute") && failExecute)
                throw new SQLException("test execute failure");
            if(type==ResultSet.class && name.startsWith("get") && failMapping)
                throw new SQLException("test mapping failure");
            try {
                Object value=method.invoke(target,args);
                if(value instanceof PreparedStatement st)return wrap(st,PreparedStatement.class);
                if(value instanceof ResultSet rs)return wrap(rs,ResultSet.class);
                return value;
            }catch(java.lang.reflect.InvocationTargetException ex){throw ex.getCause();}
        });
    }
    void assertClosed() throws SQLException {
        for(Object o:resources){
            if(o instanceof Connection c)assertTrue(c.isClosed(),"Connection must be closed");
            else if(o instanceof PreparedStatement s)assertTrue(s.isClosed(),"PreparedStatement must be closed");
            else if(o instanceof ResultSet r)assertTrue(r.isClosed(),"ResultSet must be closed");
        }
    }
}
