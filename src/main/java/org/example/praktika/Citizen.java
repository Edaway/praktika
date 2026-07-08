package org.example.praktika;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "citizens")
public class Citizen {
    @Id
    private String inn;

    @Column(name = "full_name")
    private String fullname;

    private String password;

    @OneToMany(mappedBy = "inn")
    private List<Application> applications;

    public String getInn() { return inn; }
    public void setInn(String inn) { this.inn = inn; }

    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = fullname; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<Application> getApplications() { return applications; }
    public void setApplications(List<Application> applications) { this.applications = applications; }
}