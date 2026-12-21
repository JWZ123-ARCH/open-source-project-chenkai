import java.io.*;
import java.util.Scanner;

/**
 * 联系人实体
 * 实现Serializable支持对象序列化保存到文件
 */
class Contact implements Serializable {
    private static final long serialVersionUID = 1L;
    public String name;
    public String street;
    public String city;
    public String zip;
    public String country;
    public Contact prev;
    public Contact next;

    public Contact(String name, String street, String city, String zip, String country) {
        this.name = name;
        this.street = street;
        this.city = city;
        this.zip = zip;
        this.country = country;
        this.prev = null;
        this.next = null;
    }
}

/**
 * 双向链表通讯录
 */
class AddressBook implements Serializable {
    private static final long serialVersionUID = 1L;
    public Contact head;
    public Contact tail;
    public int count;

    // 初始化通讯录
    public void initAddressBook() {
        head = null;
        tail = null;
        count = 0;
    }

    // 添加联系人
    public void enter(Scanner sc) {
        System.out.println("\n=== 添加新联系人 ===");
        System.out.print("请输入姓名: ");
        String name = sc.next();

        // 检查重名
        if(search(name) != null){
            System.out.println("已存在同名联系人！");
            return;
        }

        System.out.print("请输入街道: ");
        String street = sc.next();
        System.out.print("请输入城市: ");
        String city = sc.next();
        System.out.print("请输入邮编: ");
        String zip = sc.next();
        System.out.print("请输入国家: ");
        String country = sc.next();

        Contact newContact = new Contact(name, street, city, zip, country);

        // 添加到链表尾部
        if(tail == null){
            // 链表为空
            head = newContact;
            tail = newContact;
        }else{
            newContact.prev = tail;
            tail.next = newContact;
            tail = newContact;
        }
        count++;
        System.out.println("联系人添加成功！");
    }

    // 展示所有联系人
    public void display() {
        if(count == 0){
            System.out.println("\n通讯录为空！");
            return;
        }
        System.out.printf("\n=== 通讯录 (%d 个联系人) ===\n", count);
        System.out.printf("%-15s %-20s %-15s %-10s %-15s\n", "姓名","街道","城市","邮编","国家");
        System.out.println("-----------------------------------------------------------------------");
        Contact cur = head;
        while(cur != null){
            System.out.printf("%-15s %-20s %-15s %-10s %-15s\n",
                    cur.name, cur.street, cur.city, cur.zip, cur.country);
            cur = cur.next;
        }
    }

    // 根据姓名查找联系人
    public Contact search(String name) {
        Contact cur = head;
        while(cur != null){
            if(cur.name.equals(name)){
                return cur;
            }
            cur = cur.next;
        }
        return null;
    }

    // 删除联系人
    public void deleteContact(String name) {
        Contact contact = search(name);
        if(contact == null){
            System.out.println("未找到联系人: " + name);
            return;
        }
        // 修改前驱节点next
        if(contact.prev != null){
            contact.prev.next = contact.next;
        }else{
            // 删除头结点
            head = contact.next;
        }
        // 修改后继节点prev
        if(contact.next != null){
            contact.next.prev = contact.prev;
        }else{
            // 删除尾结点
            tail = contact.prev;
        }
        count--;
        System.out.println("联系人 " + name + " 已删除！");
    }

    // 保存通讯录到文件（对象序列化）
    public void save(String filename) {
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))){
            oos.writeObject(this);
            System.out.println("通讯录已保存到文件 " + filename);
        }catch (IOException e){
            System.out.println("无法打开文件 " + filename + " 进行写入！");
        }
    }

    // 从文件加载通讯录
    public void load(String filename) {
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))){
            AddressBook book = (AddressBook) ois.readObject();
            // 把加载出来的数据覆盖当前对象
            this.head = book.head;
            this.tail = book.tail;
            this.count = book.count;
            System.out.printf("已从文件 %s 加载 %d 个联系人\n", filename, this.count);
        }catch (IOException | ClassNotFoundException e){
            System.out.println("无法打开文件 " + filename + " 进行读取！");
        }
    }

    // 清空通讯录（释放逻辑，Java不需要手动free，置空帮助GC）
    public void freeAddressBook() {
        Contact cur = head;
        while(cur != null){
            Contact next = cur.next;
            cur.prev = null;
            cur.next = null;
            cur = next;
        }
        head = null;
        tail = null;
        count = 0;
    }
}

public class AddressBookMain {
    public static void showMenu(){
        System.out.println("\n=== 通讯录管理系统 ===");
        System.out.println("1. 添加联系人");
        System.out.println("2. 显示所有联系人");
        System.out.println("3. 查找联系人");
        System.out.println("4. 删除联系人");
        System.out.println("5. 保存通讯录");
        System.out.println("6. 加载通讯录");
        System.out.println("0. 退出系统");
        System.out.print("请选择操作 [0-6]: ");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AddressBook book = new AddressBook();
        book.initAddressBook();

        int choice;
        String name;
        String filename = "contacts.dat";

        do {
            showMenu();
            choice = sc.nextInt();
            switch (choice){
                case 1:
                    book.enter(sc);
                    break;
                case 2:
                    book.display();
                    break;
                case 3:
                    System.out.print("请输入要查找的联系人姓名: ");
                    name = sc.next();
                    Contact res = book.search(name);
                    if(res != null){
                        System.out.println("\n找到联系人: " + name);
                        System.out.println("街道: " + res.street);
                        System.out.println("城市: " + res.city);
                        System.out.println("邮编: " + res.zip);
                        System.out.println("国家: " + res.country);
                    }else{
                        System.out.println("未找到联系人: " + name);
                    }
                    break;
                case 4:
                    System.out.print("请输入要删除的联系人姓名: ");
                    name = sc.next();
                    book.deleteContact(name);
                    break;
                case 5:
                    System.out.print("请输入文件名 (默认: contacts.dat): ");
                    filename = sc.next();
                    book.save(filename);
                    break;
                case 6:
                    System.out.print("请输入文件名 (默认: contacts.dat): ");
                    filename = sc.next();
                    book.load(filename);
                    break;
                case 0:
                    System.out.println("感谢使用通讯录管理系统，再见！");
                    book.freeAddressBook();
                    break;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }while (choice != 0);
        sc.close();
    }
}
