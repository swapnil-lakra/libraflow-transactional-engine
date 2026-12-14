    package com.libraflow.libraflow_transactional_engine.entity;

    import java.util.ArrayList;
    import java.util.List;
    import java.util.Objects;

    import jakarta.persistence.Column;
    import jakarta.persistence.Entity;
    import jakarta.persistence.FetchType;
    import jakarta.persistence.GeneratedValue;
    import jakarta.persistence.GenerationType;
    import jakarta.persistence.Id;
    import jakarta.persistence.OneToMany;
    import jakarta.persistence.Table;

    @Entity
    @Table(name = "members")
    public class Member {
        
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, length = 120)
        private String name;

        @Column(nullable = false, unique = true, length = 150)
        private String email;

        @Column(name = "membership_active", nullable = false)
        private boolean membershipActive = true;

        @OneToMany(mappedBy = "member", fetch = FetchType.LAZY)
        private List<LoanRecord> loanRecords = new ArrayList<>();
        
        protected Member(){}

        public Member(String name, String email, boolean membershipActive){
            this.name = name;
            this.email = email;
            this.membershipActive = membershipActive;
        }

        public Long getId(){
            return id;
        }

        public String getName(){
            return name;
        }

        public void setName(String name){
            this.name = name;
        }

        public String getEmail(){
            return email;
        }

        public void setEmail(String email){
            this.email = email;
        }

        public boolean isMembershipActive(){
            return membershipActive;
        }

        public void setMembershipActive(boolean membershipActive){
            this.membershipActive = membershipActive;
        }

        public List<LoanRecord> getLoanRecords(){
            return loanRecords;
        }

        @Override
        public boolean equals(Object o){
            if(this == o) return true;
            if(!(o instanceof Member other)) return false;
            return id != null && Objects.equals(id, other.id);
        }

        @Override
        public int hashCode(){
            return getClass().hashCode();
        }

        @Override
        public String toString(){
            return "Member{id=" + id + ", name='" + name + "', email='" + email + "', active=" + membershipActive + "}";
        }
    }
