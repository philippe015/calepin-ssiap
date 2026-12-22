// Fixed bounded buffers, no third-party dependencies or network. One pass over vacations.
const MAX: usize = 32768;
static mut INPUT: [i32; MAX*3] = [0; MAX*3];
static mut OUTPUT: [i32; MAX*5] = [0; MAX*5];
#[no_mangle] pub extern "C" fn input_ptr() -> *mut i32 { core::ptr::addr_of_mut!(INPUT).cast() }
#[no_mangle] pub extern "C" fn output_ptr() -> *mut i32 { core::ptr::addr_of_mut!(OUTPUT).cast() }
#[no_mangle] pub extern "C" fn aggregate(n: usize, agents: usize) -> i32 {
    if n > MAX || agents > MAX { return 0; }
    unsafe {
        let input = input_ptr(); let out = output_ptr();
        core::ptr::write_bytes(out, 0, agents*5);
        for k in 0..n {
            let i = *input.add(k*3); let flags = *input.add(k*3+1); let hours = *input.add(k*3+2);
            if i < 0 || i as usize >= agents || !(0..=48).contains(&hours) || !(0..=7).contains(&flags) { return 0; }
            let p = out.add(i as usize*5);
            *p.add((flags & 1) as usize) += 1;
            *p.add(2) += (flags >> 1) & 1;
            *p.add(3) += hours;
            if flags & 4 != 0 { *p.add(4) += hours; }
        }
    }
    1
}
