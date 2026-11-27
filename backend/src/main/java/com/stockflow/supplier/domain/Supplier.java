package com.stockflow.supplier.domain;

import java.util.UUID;

import com.stockflow.workspace.domain.Workspace;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "suppliers")
public class Supplier {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "workspace_id", nullable = false)
	private Workspace workspace;

	@Column(nullable = false, length = 255)
	private String name;

	@Column(name = "contact_name", length = 255)
	private String contactName;

	@Column(length = 255)
	private String email;

	@Column(length = 64)
	private String phone;

	@Column(nullable = false)
	private boolean active = true;

	protected Supplier() {
	}

	public Supplier(Workspace workspace, String name, String contactName, String email, String phone, boolean active) {
		this.workspace = workspace;
		update(name, contactName, email, phone, active);
	}

	public void update(String name, String contactName, String email, String phone, boolean active) {
		this.name = name;
		this.contactName = contactName;
		this.email = email;
		this.phone = phone;
		this.active = active;
	}

	public UUID getId() {
		return id;
	}

	public Workspace getWorkspace() {
		return workspace;
	}

	public String getName() {
		return name;
	}

	public String getContactName() {
		return contactName;
	}

	public String getEmail() {
		return email;
	}

	public String getPhone() {
		return phone;
	}

	public boolean isActive() {
		return active;
	}
}
