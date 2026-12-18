package dao;

import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import model.Amount;
import model.Employee;
import model.Product;

public class DaoImplJDBC implements Dao {
	Connection connection;

	@Override
	public void connect() {
		// Define connection parameters
		String url = "jdbc:mysql://localhost:3306/shop";
		String user = "root";
		String pass = "";
		try {
			this.connection = DriverManager.getConnection(url, user, pass);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void disconnect() {
		// TODO Auto-generated method stub
		if (connection != null) {
			try {
				connection.close();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

	}

	@Override
	public Employee getEmployee(int employeeId, String password) {
		Employee employee = null;
		String query = "select * from employee where employeeId= ? and password = ? ";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, employeeId);
			ps.setString(2, password);
			// System.out.println(ps.toString());
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					employee = new Employee(rs.getInt(1), rs.getString(2), rs.getString(3));
				}
			}
		} catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
		}
		return employee;
	}

	@Override
	public ArrayList<Product> getInventory() {
		ArrayList<Product> inventory = new ArrayList<Product>();
		String query = "select id, name, wholesalerPrice, available, stock from inventory";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			try (ResultSet rs = ps.executeQuery()) {
				// one row = one product
				while (rs.next()) {
					Product product = new Product(rs.getString("name"), new Amount(rs.getDouble("wholesalerPrice")),
							rs.getBoolean("available"), rs.getInt("stock"));
					// keep the id from the table, we need it to update and delete
					product.setId(rs.getInt("id"));
					inventory.add(product);
				}
			}
		} catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
		}
		return inventory;
	}

	@Override
	public boolean writeInventory(ArrayList<Product> inventory) {
		// created_at is filled by the database (default current_timestamp)
		String query = "insert into historical_inventory (id_product, name, wholesalerPrice, available, stock) "
				+ "values (?, ?, ?, ?, ?)";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			// one product = one row
			for (Product product : inventory) {
				ps.setInt(1, product.getId());
				ps.setString(2, product.getName());
				ps.setDouble(3, product.getWholesalerPrice().getValue());
				ps.setBoolean(4, product.isAvailable());
				ps.setInt(5, product.getStock());
				ps.executeUpdate();
			}
			return true;
		} catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public void addProduct(Product product) {
		String query = "insert into inventory (name, wholesalerPrice, available, stock) values (?, ?, ?, ?)";

		try (PreparedStatement ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, product.getName());
			ps.setDouble(2, product.getWholesalerPrice().getValue());
			ps.setBoolean(3, product.isAvailable());
			ps.setInt(4, product.getStock());
			ps.executeUpdate();

			// save the id the database gave us into the product
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					product.setId(rs.getInt(1));
				}
			}
		} catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
		}
	}

	@Override
	public void updateProduct(Product product) {
		String query = "update inventory set name = ?, wholesalerPrice = ?, available = ?, stock = ? where id = ?";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, product.getName());
			ps.setDouble(2, product.getWholesalerPrice().getValue());
			ps.setBoolean(3, product.isAvailable());
			ps.setInt(4, product.getStock());
			ps.setInt(5, product.getId());
			ps.executeUpdate();
		} catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
		}
	}

	@Override
	public void deleteProduct(int productId) {
		String query = "delete from inventory where id = ?";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, productId);
			ps.executeUpdate();
		} catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
		}
	}

}
